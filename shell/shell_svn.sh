# svn co "https://svne1.access.nsn.com/isource/svnroot/BTS_SC_UL_PHY_TDD/A_TDLTE/CITA/CIRelated/rpcc/svninfo" 
svn_rev="r36801"
svn_url="https://svne1.access.nsn.com/isource/svnroot/fourgmax/branches/FeatureBuild_1911"
# current_day=$(date "+%Y-%m-%dT%H:%M:%S")
# last_day=$(date +"%Y-%m-%dT%H:%M:%S" -d "-24hour")
# svn_cmd="svn log -r {${last_day}}:{${current_day}} ${svn_url}"
# waiting_for_run_rev=$(${svn_cmd}| grep "|" | awk -F"|"  -v rev=$svn_rev '{if ($1>rev) {printf $1;}}')
# waiting_for_run_rev_list=(${waiting_for_run_rev//})
# next_run_rev=${waiting_for_run_rev_list[0]}
# echo "============"$next_run_rev
# if [[ ! $next_run_rev ]]; then
# 	sh "exit1"
# fi
current_run_rev="36801"
newest_rev=$(svn info ${svn_url}|grep "Revision:" | awk -F": " '{print $2}')
echo $newest_rev
svn_cmd="svn log -r ${current_run_rev}:${newest_rev} ${svn_url}"
waiting_for_run_rev=$(${svn_cmd}| grep "|" | awk -F"|"  -v rev=$svn_rev '{if ($1>rev) {printf $1;}}')
waiting_for_run_rev_list=(${waiting_for_run_rev//})
echo ${waiting_for_run_rev_list[@]}
next_run_rev=${waiting_for_run_rev_list[1]}
echo "============"$next_run_rev
if [[ ! $next_run_rev ]]; then
	sh "exit 1"
fi
