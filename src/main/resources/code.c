struct student{
    char* name;  //姓名
    int num;  //学号
    int age;  //年龄    
    float score[5];  //成绩
};
void main(){
    int sum = 0;
    student Li={"Li ping", 5, 18, {80,90,100,86,95}};
    for(int i=0;i<5;i++) sum+=Li.score[i];     
    printf("%d ", sum);   
 }

