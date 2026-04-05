#include<stdio.h>
#include<windows.h>
#include<iostream>
using namespace std;
int main(){
	STARTUPINFO sui;
	ZeroMemory(&sui,sizeof(sui));
	sui.cb=sizeof(STARTUPINFO);
	PROCESS_INFORMATION pi;
	int sum=0;
	char content[100]="";
	if(CreateProcess(".\\child.exe",NULL,NULL,NULL,FALSE,CREATE_NEW_CONSOLE,NULL,NULL,&sui,&pi)){
		cout<<"子进程创建成功！\n"<<endl;
		for(int i=1;i<=100;i++){
			sum+=i;
			Sleep(5);
			cout<<sum<<endl;
		}
		WaitForSingleObject(pi.hProcess,10000);
		FILE *fp=fopen(".\\testfile.txt","r");
		fread(content,sizeof(char),100,fp);
		cout<<"文件内容：\n"<<content<<endl;
		fclose(fp);
	}
	else{
		cout<<"创建子进程失败！\n"<<endl;
	}
	cout<<"实验结束！"<<endl;
	return 0;
}
