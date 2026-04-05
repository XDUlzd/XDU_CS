#include<iostream>
#include<windows.h>
#include<stdio.h>
using namespace std;
static int count;
DWORD WINAPI ThreadProc(LPVOID lpParameter){
	printf("新进程运行！\n\n");
	for(count=1;count<=10;count+=2){
		printf("now,线程：count=%d\n\n",count);
	}
	printf("等待线程3秒...\n\n");
	Sleep(3000);
	return 0;
}
int main(){
	 count=20;
	 printf("进程运行！\n\n进程：count=%d\n\n",count);
	 HANDLE hEvent=CreateThread(NULL,0,ThreadProc,NULL,0,NULL);
	 WaitForSingleObject(hEvent,5000);
	 CloseHandle(hEvent);
	 printf("now,count=%d\n\n",count);
	 return 0;
}
