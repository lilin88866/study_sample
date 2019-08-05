#！/bin/bash  
name=yushuang  
var=name  

############
# 
# #variable=`command`
# variable=$(command)
################
res=`eval echo '$'"$var"`
echo ${res}
res=$(eval echo '$'"$var")
echo $res
work_dir=`pwd`

work_dir=`echo $work_dir | sed 's/\//_/g'`
file_count=`ls | wc -l`

echo "work_dir = " $work_dir
echo "file_count = " $file_count

eval echo "BASE${work_dir}_$file_count = " '$BASE'${work_dir}_$file_count


begin_time=`date +%s`    #开始时间，使用``替换
sleep 2s                #休眠20秒
finish_time=$(date +%s)  #结束时间，使用$()替换
run_time=$((finish_time - begin_time))  #时间差
echo ${run_time}

echo $@, $1,$#，$$, $?,$*   #ll aa, ll,2，1113, 0 $?上一个命令的推出状态,ll aa 如果参数个数太多，达到或者超过了 10 个，那么就得用${n}的形式来接收了，例如 ${10}、${23}。{ }的作用是为了帮助解释器识别参数的边界，这跟使用变量时加{ }是一样的效果。


