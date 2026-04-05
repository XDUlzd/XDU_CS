#include <stdio.h>
#include <stdlib.h>
#include <sys/types.h>
#include <sys/stat.h>
#include <sys/ioctl.h>
#include <fcntl.h>
#include <unistd.h>
#include <errno.h>
#include <string.h>

int main()
{
    int fd;
    int ret;
    unsigned long long result;
    
    printf("Testing edu device factorial calculation...\n");
    
    fd = open("/dev/edu", O_RDWR);
    if (fd == -1)
    {
        perror("Cannot open /dev/edu");
        printf("Make sure the driver is loaded and device node exists\n");
        return -1;
    }
    
    printf("Device opened successfully\n");
    
    // 计算10的阶乘
    printf("\n=== Testing factorial of 10 ===\n");
    ret = ioctl(fd, 0, 10);
    if (ret < 0) {
        perror("ioctl write failed");
        close(fd);
        return -1;
    }
    printf("ioctl write: sent value 10\n");
    
    // 等待计算完成
    sleep(1);
    
    ret = ioctl(fd, 1, 0);
    if (ret < 0) {
        perror("ioctl read failed");
        close(fd);
        return -1;
    }
    result = (unsigned long long)ret;
    printf("ioctl read: got result %llu\n", result);
    printf("Expected: 3628800, Match: %s\n", result == 3628800 ? "YES" : "NO");
    
    // 计算5的阶乘
    printf("\n=== Testing factorial of 5 ===\n");
    ret = ioctl(fd, 0, 5);
    if (ret < 0) {
        perror("ioctl write failed");
        close(fd);
        return -1;
    }
    printf("ioctl write: sent value 5\n");
    
    // 等待计算完成
    sleep(1);
    
    ret = ioctl(fd, 1, 0);
    if (ret < 0) {
        perror("ioctl read failed");
        close(fd);
        return -1;
    }
    result = (unsigned long long)ret;
    printf("ioctl read: got result %llu\n", result);
    printf("Expected: 120, Match: %s\n", result == 120 ? "YES" : "NO");
    
    close(fd);
    printf("\nTest completed successfully.\n");
    return 0;
}