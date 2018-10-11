// test.groovy

LIST  getTestlineAndSwRev()
{
      // def sql = Sql.newInstance('jdbc:mysql://10.97125.163:3306/big_testline', 'root', 
      //    'root', 'com.mysql.jdbc.Driver')  
			
      // sql.eachRow('select * from employee') {
      //    tp -> 
      //    println([tp.FIRST_NAME,tp.LAST_NAME,tp.age,tp.sex,tp.INCOME])
      // }  
		
      // sql.close()
      def python_cmd=""
      def exect_cmd=cmd.execute()
      exect_cmd.waitFor()
      def python_return=exect_cmd.exitValue()

      return python_return
}