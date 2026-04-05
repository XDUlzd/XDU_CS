CC=gcc
CFLAGS=-std=c11 -Wall -Wextra

ifneq ($(KERNELRELEASE),)
obj-m := edu_dev.o
else
KDIR := /lib/modules/$(shell uname -r)/build
PWD := $(shell pwd)

all:
	$(MAKE) -C $(KDIR) M=$(PWD) modules
	$(CC) $(CFLAGS) -o user_space user_space.c

clean:
	rm -f *.ko *.o *.symvers *.cmd *.cmd.o .*.cmd *.mod *.mod.c *.order user_space

install:
	$(MAKE) -C $(KDIR) M=$(PWD) modules
	-sudo rmmod edu_dev 2>/dev/null || true
	sudo insmod edu_dev.ko
	sudo mknod /dev/edu c 200 0 2>/dev/null || true
	sudo chmod 666 /dev/edu
	$(CC) $(CFLAGS) -o user_space user_space.c
	@echo "Installation complete. Check dmesg for driver status."

uninstall:
	-sudo rmmod edu_dev 2>/dev/null || true
	-sudo rm -f /dev/edu
	rm -f user_space
	@echo "Uninstall complete."

test: install
	@echo "Waiting for device to initialize..."
	@sleep 2
	@echo "Running test..."
	sudo ./user_space

debug: install
	@echo "Installation complete. Now monitoring kernel messages..."
	@echo "Run 'sudo ./user_space' in another terminal"
	watch "dmesg | tail -20"

endif