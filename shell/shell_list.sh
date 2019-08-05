# shell_list.sh
# array_name=(ele1  ele2  ele3 ... elen)
arr=(20 56 "http://c.biancheng.net/shell/")
echo ${arr[2]} ,${arr[*]}, ${arr[@]} ,${#arr[@]} ,${#arr[*]} #${array_name[index]} ,获取数组元素的值

unset arr[1]  #使用 unset 关键字来删除数组元素
echo ${arr[@]}

array1=(23 56)
array2=(99 "http://c.biancheng.net/shell/")
array_new=(${array1[@]} ${array2[*]})
echo ${array_new[@]}  #也可以写作 ${array_new[*]}


因为shell 数组没有追加函数可以
利用数组的长度来追加元素
获取数组的长度：${#arr[*]}

arr[${#arr[*]}]=追加的元素

for var in ${arr[@]}
do
   echo "打印的内容："$var
done


for (( i = 0; i < 10; i++ )); do
	#statements
done

GERRIT_BRANCH="cpiArea/MB_PS"
SCT_UNSTABLE_JOBS="sct_64trx_suite9_8layer_stablity_only_for_unstabel_test"


if [[ $(echo 'cpiArea/MB_PS,master' | grep "${GERRIT_BRANCH}" ) ]]; then

   echo "ok"
fi

if ! [[ $(echo 'cpiArea/MB_PS,master' | grep "${GERRIT_BRANCH}" ) ]]; then

   echo "ok"
fi
