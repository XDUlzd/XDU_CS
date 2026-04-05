#include<stdio.h>
#include<windows.h>
#include<iostream>
using namespace std;
int main(){
	cout<<"子进程开始运行"<<endl;
	const char *sentence1="abcdefghi\n";
	const char *sentence2="123456789\n";
	FILE *fp;
	if(fp=fopen(".\\testfile.txt","w+")){
		cout<<"文件打开成功！\n"<<endl;
		fwrite(sentence1,strlen(sentence1),1,fp);
		fwrite(sentence2,strlen(sentence2),1,fp);
		cout<<"写入数据成功！\n"<<endl;
		fclose(fp);
		fp=fopen(".\\testfile.txt","r");
		cout<<"当前文件中的内容如下：\n"<<endl;
		char ch=fgetc(fp);
		while(ch!=EOF){
			putchar(ch);
			ch=fgetc(fp);
		} 
		fclose(fp);
	}
	else{
		cout<<"创建文件失败！\n"<<endl; 
	}
	system("pause");
	return 0;
}
