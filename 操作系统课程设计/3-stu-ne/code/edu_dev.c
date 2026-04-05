#include <asm/io.h>
#include <linux/module.h>
#include <linux/pci.h>
#include <linux/delay.h>
#include <linux/pid.h>
#include <linux/kernel.h>
#include <linux/kthread.h>
#include <linux/types.h>
#include <linux/slab.h>
#include <linux/atomic.h>
#include <linux/mutex.h>
#include <linux/fs.h>

// 保存edu设备信息
struct edu_dev_info
{
    resource_size_t io;
    long range, flags;
    void __iomem *ioaddr;
    int irq;
    struct mutex device_lock;  // 使用mutex代替自旋锁
};

static struct pci_device_id id_table[] = {
    {PCI_DEVICE(0x1234, 0x11e8)}, // edu设备id
    {0} // 最后一组是0，表示结束
};

// 每个设备实例的私有数据
static DEFINE_MUTEX(global_lock);
static atomic_t device_count = ATOMIC_INIT(0);
static struct edu_dev_info *global_edu_info = NULL;

struct user_data
{
    int id;
    atomic64_t data;
    struct edu_dev_info *edu_info;  // 指向设备信息
};

struct thread_data
{
    struct user_data* user_data_ptr;
    int input_data;
    struct task_struct *thread;
};

/// @brief edu设备发现函数
static int edu_driver_probe(struct pci_dev *dev, const struct pci_device_id *id)
{
    int ret = 0;
    struct edu_dev_info *edu_info;
    
    printk(KERN_INFO "executing edu driver probe function!\n");

    ret = pci_enable_device(dev);
    if (ret)
    {
        printk(KERN_ERR "IO Error: failed to enable PCI device\n");
        return -EIO;
    }

    // 为edu_dev_info实例分配内存
    edu_info = kzalloc(sizeof(struct edu_dev_info), GFP_KERNEL);
    if (!edu_info) {
        printk(KERN_ERR "Failed to allocate memory for edu_dev_info\n");
        ret = -ENOMEM;
        goto out_disable;
    }

    // 初始化mutex
    mutex_init(&edu_info->device_lock);

    ret = pci_request_regions(dev, "edu_driver");
    if (ret)
    {
        printk(KERN_ERR "PCI request regions error!\n");
        goto out_free_info;
    }

    // 将BAR的总线地址映射到系统内存的虚拟地址
    edu_info->ioaddr = pci_ioremap_bar(dev, 0);
    if (!edu_info->ioaddr) {
        printk(KERN_ERR "Failed to map BAR0\n");
        ret = -ENOMEM;
        goto out_release;
    }

    pci_set_drvdata(dev, edu_info);
    
    // 设置全局设备指针（简单情况下假设只有一个设备）
    mutex_lock(&global_lock);
    global_edu_info = edu_info;
    atomic_inc(&device_count);
    mutex_unlock(&global_lock);
    
    printk(KERN_INFO "Probe succeeds. PCIE ioport mapped to 0x%p, device count: %d\n", 
           edu_info->ioaddr, atomic_read(&device_count));

    return 0;

out_release:
    pci_release_regions(dev);
out_free_info:
    kfree(edu_info);
out_disable:
    pci_disable_device(dev);
    return ret;
}

/// @brief edu设备移除函数
static void edu_driver_remove(struct pci_dev *dev)
{
    // 获取edu_dev_info实例地址
    struct edu_dev_info *edu_info = pci_get_drvdata(dev);
    
    printk(KERN_INFO "Removing edu device\n");
    
    if (edu_info) {
        mutex_lock(&global_lock);
        if (global_edu_info == edu_info) {
            global_edu_info = NULL;
        }
        atomic_dec(&device_count);
        mutex_unlock(&global_lock);
        
        if (edu_info->ioaddr) {
            iounmap(edu_info->ioaddr); // 取消地址映射
        }
        
        mutex_destroy(&edu_info->device_lock);
        kfree(edu_info); // 释放edu_dev_info实例
    }
    
    pci_release_regions(dev);
    pci_disable_device(dev);
    printk(KERN_INFO "Device removed successfully\n");
}

MODULE_DEVICE_TABLE(pci, id_table);

static struct pci_driver pci_driver = {
    .name = "edu_driver",
    .id_table = id_table,
    .probe = edu_driver_probe,
    .remove = edu_driver_remove,
};

// =============================================================================== //

#define EDU_DEV_MAJOR 200  /* 主设备号 */
#define EDU_DEV_NAME "edu" /* 设备名 */

static atomic_t current_id = ATOMIC_INIT(0);

static int kthread_handler(void *data)
{
    struct thread_data* thread_data_ptr = (struct thread_data*)data;
    struct user_data* user_data_ptr = thread_data_ptr->user_data_ptr;
    uint32_t value = thread_data_ptr->input_data;
    uint32_t result = 1;
    struct edu_dev_info *edu_info = user_data_ptr->edu_info;
    
    printk(KERN_INFO "kthread_handler: starting factorial for value %d\n", value);

    if (edu_info && edu_info->ioaddr) {
        // 使用mutex保护设备访问（mutex可以睡眠）
        if (mutex_lock_interruptible(&edu_info->device_lock)) {
            printk(KERN_ERR "kthread_handler: interrupted while waiting for lock\n");
            goto out;
        }
        
        printk(KERN_DEBUG "kthread_handler: acquired device lock\n");
        
        // 安全地访问设备 - 先验证映射
        if (!edu_info->ioaddr) {
            printk(KERN_ERR "kthread_handler: ioaddr is NULL after lock!\n");
            mutex_unlock(&edu_info->device_lock);
            goto out;
        }
        
        // 写入阶乘值到设备寄存器（偏移0x08）
        printk(KERN_DEBUG "kthread_handler: writing value %d to device\n", value);
        writel(value, edu_info->ioaddr + 0x08);
        
        // 短暂延迟，让设备完成计算
        msleep(10);
        
        // 从同一寄存器读取计算结果
        result = readl(edu_info->ioaddr + 0x08);
        printk(KERN_DEBUG "kthread_handler: read result %u from device\n", result);
        
        mutex_unlock(&edu_info->device_lock);
        printk(KERN_DEBUG "kthread_handler: released device lock\n");
        
    } else {
        printk(KERN_WARNING "kthread_handler: no device available, using software calculation\n");
        // 软件计算回退
        for (int i = 1; i <= value && i <= 12; i++) {
            result *= i;
        }
    }

out:
    // 原子性地将结果写入user_data
    atomic64_set(&user_data_ptr->data, result);
    
    printk(KERN_INFO "kthread_handler: factorial calculation %d! = %u\n", value, result);
    
    // 释放线程数据
    kfree(thread_data_ptr);
    
    return 0;
}

/// @brief open处理函数
static int edu_dev_open(struct inode *inode, struct file *filp)
{
    struct user_data* user_data_ptr;
    
    user_data_ptr = kzalloc(sizeof(struct user_data), GFP_KERNEL);
    if (!user_data_ptr) {
        return -ENOMEM;
    }
    
    user_data_ptr->id = atomic_inc_return(&current_id) - 1;
    atomic64_set(&user_data_ptr->data, 0);
    
    // 关联设备信息
    mutex_lock(&global_lock);
    user_data_ptr->edu_info = global_edu_info;
    mutex_unlock(&global_lock);
    
    // 设置filp->private_data
    filp->private_data = user_data_ptr;
    
    printk(KERN_INFO "Device opened by process %d, edu_info: %p\n", 
           user_data_ptr->id, user_data_ptr->edu_info);
    return 0;
}

/// @brief close处理函数
static int edu_dev_release(struct inode *inode, struct file *filp)
{
    struct user_data* user_data_ptr = filp->private_data;
    if (user_data_ptr) {
        kfree(user_data_ptr); // 释放open中分配的内存
        filp->private_data = NULL;
    }
    printk(KERN_INFO "Device closed\n");
    return 0;
}

/// @brief ioctl处理函数
static long edu_dev_unlocked_ioctl(struct file *pfilp_t, unsigned int cmd, unsigned long arg)
{
    struct user_data* user_data_ptr = pfilp_t->private_data;
    struct thread_data *thread_data;
    struct task_struct *thread;
    int ret = 0;
    
    if (!user_data_ptr) {
        return -EBADF;
    }
    
    switch (cmd) {
    case 0: // 写入数据并开始计算
        thread_data = kmalloc(sizeof(struct thread_data), GFP_KERNEL);
        if (!thread_data) {
            return -ENOMEM;
        }
        
        thread_data->user_data_ptr = user_data_ptr;
        thread_data->input_data = (int)arg;
        
        // 创建内核线程进行阶乘计算
        thread = kthread_create(kthread_handler, thread_data, "edu_factorial_%d", user_data_ptr->id);
        if (IS_ERR(thread)) {
            kfree(thread_data);
            return PTR_ERR(thread);
        }
        
        thread_data->thread = thread;
        wake_up_process(thread);
        
        printk(KERN_INFO "Started factorial calculation for value: %d\n", (int)arg);
        break;
        
    case 1: // 读取计算结果
        ret = (long)atomic64_read(&user_data_ptr->data);
        printk(KERN_DEBUG "Returning factorial result: %ld\n", ret);
        break;
        
    default:
        return -EINVAL;
    }
    
    return ret;
}

static struct file_operations edu_dev_fops = {
    .owner = THIS_MODULE,
    .open = edu_dev_open,
    .release = edu_dev_release,
    .unlocked_ioctl = edu_dev_unlocked_ioctl,
};

/// @brief 驱动程序初始化
static int __init edu_driver_init(void)
{
    int ret = 0;
    
    printk(KERN_INFO "HELLO PCI - Initializing edu driver\n");
    
    // 初始化全局锁
    mutex_init(&global_lock);
    
    // 注册字符设备
    ret = register_chrdev(EDU_DEV_MAJOR, EDU_DEV_NAME, &edu_dev_fops);
    if (ret < 0)
    {
        printk(KERN_ERR "Failed to register char device, error: %d\n", ret);
        return ret;
    }
    printk(KERN_INFO "Char device registered, major: %d\n", EDU_DEV_MAJOR);
    
    // 注册edu pci设备
    ret = pci_register_driver(&pci_driver);
    if (ret)
    {
        printk(KERN_ERR "Failed to register PCI driver, error: %d\n", ret);
        unregister_chrdev(EDU_DEV_MAJOR, EDU_DEV_NAME);
        return ret;
    }
    
    printk(KERN_INFO "edu driver initialized successfully\n");
    return 0;
}

/// @brief 驱动程序注销
static void __exit edu_driver_exit(void)
{
    printk(KERN_INFO "Unloading edu driver\n");
    
    // 注销字符设备
    unregister_chrdev(EDU_DEV_MAJOR, EDU_DEV_NAME);
    
    // 注销edu pci设备
    pci_unregister_driver(&pci_driver);
    
    mutex_destroy(&global_lock);
    
    printk(KERN_INFO "GOODBYE PCI - edu driver unloaded\n");
}

MODULE_LICENSE("GPL");
MODULE_AUTHOR("Edu Driver Author");
MODULE_DESCRIPTION("PCI Education Device Driver");

module_init(edu_driver_init);
module_exit(edu_driver_exit);