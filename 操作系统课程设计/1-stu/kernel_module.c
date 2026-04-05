#include <linux/module.h>    
#include <linux/kernel.h>    
#include <linux/list.h>     
#include <linux/sched.h>    
#include <linux/slab.h>      
#include <linux/kthread.h>   
#include <linux/spinlock.h>  
#include <linux/delay.h>     

struct pid_node {
    int pid;                
    char comm[16];          
    struct list_head list;  
};

static struct list_head g_pid_list;       
static struct task_struct *g_thread1;     
static struct task_struct *g_thread2;     
static spinlock_t g_list_lock;            

static int thread1_func(void *data) {
    struct task_struct *p;          
    struct pid_node *new_node;      

    while (!kthread_should_stop()) {  
        for_each_process(p) {
            spin_lock(&g_list_lock);

            new_node = kmalloc(sizeof(struct pid_node), GFP_KERNEL);
            if (!new_node) {  
                spin_unlock(&g_list_lock);
                printk(KERN_ERR "thread1: kmalloc failed\n");
                continue;
            }

            new_node->pid = p->tgid;  
            strncpy(new_node->comm, p->comm, sizeof(new_node->comm) - 1);  
            new_node->comm[sizeof(new_node->comm) - 1] = '\0';  

            list_add_tail(&new_node->list, &g_pid_list);

            spin_unlock(&g_list_lock);
        }

        msleep_interruptible(1000);
    }

    printk(KERN_INFO "thread1: exit successfully\n");
    return 0;  
}

static int thread2_func(void *data) {
    struct pid_node *curr_node;  

    while (!kthread_should_stop()) {  
        spin_lock(&g_list_lock);

        if (!list_empty(&g_pid_list)) {
            curr_node = list_first_entry(&g_pid_list, struct pid_node, list);

            printk(KERN_INFO "pid:%d name:%s\n", curr_node->pid, curr_node->comm);

            list_del(&curr_node->list);

            kfree(curr_node);
        }

        spin_unlock(&g_list_lock);

        msleep_interruptible(500);
    }

    printk(KERN_INFO "thread2: exit successfully\n");
    return 0;
}

static int __init kernel_module_init(void) {
    INIT_LIST_HEAD(&g_pid_list);

    spin_lock_init(&g_list_lock);

    g_thread1 = kthread_create(thread1_func, NULL, "thread1");
    if (IS_ERR(g_thread1)) {  
        printk(KERN_ERR "init: create thread1 failed\n");
        return PTR_ERR(g_thread1);  
    }
    wake_up_process(g_thread1);

    g_thread2 = kthread_create(thread2_func, NULL, "thread2");
    if (IS_ERR(g_thread2)) {
        printk(KERN_ERR "init: create thread2 failed\n");
        kthread_stop(g_thread1);  
        return PTR_ERR(g_thread2);
    }
    wake_up_process(g_thread2);  

    printk(KERN_INFO "kernel_module: init successfully\n");
    return 0;  
}

static void __exit kernel_module_exit(void) {
    struct list_head *pos, *n;    
    struct pid_node *curr_node;   

    if (!IS_ERR(g_thread1)) {
        kthread_stop(g_thread1);
    }
    if (!IS_ERR(g_thread2)) {
        kthread_stop(g_thread2);
    }

    spin_lock(&g_list_lock);  
    list_for_each_safe(pos, n, &g_pid_list) {
        curr_node = list_entry(pos, struct pid_node, list);
        list_del(pos);  
        kfree(curr_node);  
    }
    spin_unlock(&g_list_lock);  

    printk(KERN_INFO "kernel_module: exit successfully\n");
}

module_init(kernel_module_init);  
module_exit(kernel_module_exit);  
MODULE_LICENSE("GPL");            
MODULE_DESCRIPTION("PID List Kernel Module");  
MODULE_AUTHOR("lzd");      