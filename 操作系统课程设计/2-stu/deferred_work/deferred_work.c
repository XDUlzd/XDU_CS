#include <linux/module.h>
#include <linux/kernel.h>
#include <linux/init.h>
#include <linux/sched.h>
#include <linux/kthread.h>
#include <linux/slab.h>
#include <linux/delay.h>
#include <linux/workqueue.h>
#include <linux/atomic.h>

MODULE_LICENSE("GPL");
MODULE_AUTHOR("LiZhidong");
MODULE_DESCRIPTION("deferred work");

// 定义起始学号
#define STUDENT_ID_BASE 380
#define NUM_WORKS 10

/// @brief 存放work_struct与id信息
struct work_ctx {
    struct work_struct work;
    int current_id;
    atomic_t completed; // 用于跟踪完成状态
};

// 全局变量定义
static struct work_ctx works[NUM_WORKS];
static struct delayed_work my_delayed_work;
static struct task_struct *threads[NUM_WORKS];
static atomic_t threads_running = ATOMIC_INIT(0);

/// @brief kthread执行体
/// @param data 传入参数（work_ctx指针）
/// @return 线程退出码
static int kthread_handler(void *data)
{
    struct work_ctx *ctx = (struct work_ctx *)data;
    
    if (!ctx) {
        printk(KERN_ERR "kthread_handler: Invalid context data\n");
        return -EINVAL;
    }
    
    // 标记线程开始运行
    atomic_inc(&threads_running);
    
    // 模拟一些处理时间，增加执行顺序的随机性
    msleep_interruptible((ctx->current_id % 3) * 10);
    
    // 打印学号信息
    printk(KERN_INFO "kthread : %d\n", ctx->current_id);
    
    // 标记任务完成
    atomic_set(&ctx->completed, 1);
    atomic_dec(&threads_running);
    
    // 更安全的线程停止检查
    while (!kthread_should_stop()) {
        set_current_state(TASK_INTERRUPTIBLE);
        schedule_timeout(msecs_to_jiffies(100));
    }
    
    set_current_state(TASK_RUNNING);
    printk(KERN_DEBUG "kthread %d stopped\n", ctx->current_id);
    return 0;
}

/// @brief work queue执行体
/// @param work work_struct指针
static void work_queue_handler(struct work_struct *work)
{
    struct work_ctx *ctx = container_of(work, struct work_ctx, work);
    
    if (!ctx) {
        printk(KERN_ERR "work_queue_handler: Invalid work context\n");
        return;
    }
    
    // workqueue按顺序执行，不需要额外延迟
    printk(KERN_INFO "work queue : %d\n", ctx->current_id);
    
    // 标记任务完成
    atomic_set(&ctx->completed, 1);
}

/// @brief delayed work执行体
/// @param work work_struct指针
static void delayed_work_handler(struct work_struct *work)
{
    printk(KERN_INFO "delayed work!\n");
}

/// @brief 清理所有资源
static void cleanup_resources(void)
{
    int i;
    int timeout = 50; // 最多等待5秒
    
    printk(KERN_DEBUG "Starting resource cleanup\n");
    
    // 取消延迟工作
    cancel_delayed_work_sync(&my_delayed_work);
    
    // 发送停止信号给所有线程
    for (i = 0; i < NUM_WORKS; i++) {
        if (threads[i] && !IS_ERR(threads[i])) {
            kthread_stop(threads[i]);
            printk(KERN_DEBUG "Stopped thread %d\n", i);
        }
    }
    
    // 等待线程真正停止
    while (atomic_read(&threads_running) > 0 && timeout-- > 0) {
        printk(KERN_DEBUG "Waiting for %d threads to stop\n", 
               atomic_read(&threads_running));
        msleep(100);
    }
    
    // 取消所有workqueue工作（避免使用flush_scheduled_work）
    for (i = 0; i < NUM_WORKS; i++) {
        cancel_work_sync(&works[i].work);
    }
    
    printk(KERN_DEBUG "Resource cleanup completed\n");
}

/// @brief 检查所有任务是否完成
static bool all_tasks_completed(void)
{
    int i;
    for (i = 0; i < NUM_WORKS; i++) {
        if (!atomic_read(&works[i].completed)) {
            return false;
        }
    }
    return true;
}

/// @brief 内核模块初始化
/// @return 初始化状态
static int __init deferred_work_init(void)
{
    int i;
    int ret = 0;
    
    printk(KERN_INFO "deferred work module init\n");
    
    // 初始化原子变量
    atomic_set(&threads_running, 0);
    
    // 初始化workqueue相关工作
    for (i = 0; i < NUM_WORKS; i++) {
        works[i].current_id = STUDENT_ID_BASE + i;
        atomic_set(&works[i].completed, 0);
        INIT_WORK(&works[i].work, work_queue_handler);
        
        // 调度workqueue工作
        if (!schedule_work(&works[i].work)) {
            printk(KERN_ERR "Failed to schedule work %d\n", i);
            ret = -EBUSY;
            goto cleanup;
        }
    }
    
    // 创建并启动内核线程
    for (i = 0; i < NUM_WORKS; i++) {
        threads[i] = kthread_create(kthread_handler, &works[i], 
                                   "kthread_%d", works[i].current_id);
        if (IS_ERR(threads[i])) {
            ret = PTR_ERR(threads[i]);
            threads[i] = NULL;
            printk(KERN_ERR "Failed to create kthread %d: %d\n", i, ret);
            goto cleanup;
        }
        
        // 唤醒线程
        wake_up_process(threads[i]);
        printk(KERN_DEBUG "Started kthread %d\n", works[i].current_id);
    }
    
    // 初始化并调度延迟工作（5秒后执行）
    INIT_DELAYED_WORK(&my_delayed_work, delayed_work_handler);
    if (!schedule_delayed_work(&my_delayed_work, msecs_to_jiffies(5000))) {
        printk(KERN_ERR "Failed to schedule delayed work\n");
        ret = -EBUSY;
        goto cleanup;
    }
    
    printk(KERN_INFO "All works and threads scheduled successfully\n");
    return 0;

cleanup:
    cleanup_resources();
    return ret;
}

/// @brief 内核模块退出
static void __exit deferred_work_exit(void)
{
    int timeout = 50; // 最多等待5秒
    
    printk(KERN_INFO "Starting deferred work module cleanup...\n");
    
    // 等待所有线程完成或超时
    while (atomic_read(&threads_running) > 0 && timeout-- > 0) {
        printk(KERN_DEBUG "Waiting for %d threads to complete...\n", 
               atomic_read(&threads_running));
        msleep(100);
    }
    
    if (atomic_read(&threads_running) > 0) {
        printk(KERN_WARNING "Some threads still running, forcing cleanup\n");
    }
    
    // 清理资源
    cleanup_resources();
    
    // 验证所有任务完成状态
    if (all_tasks_completed()) {
        printk(KERN_INFO "All tasks completed successfully\n");
    } else {
        printk(KERN_WARNING "Some tasks may not have completed\n");
    }
    
    printk(KERN_INFO "deferred work module exit\n");
}

module_init(deferred_work_init);
module_exit(deferred_work_exit);