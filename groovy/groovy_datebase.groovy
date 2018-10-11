// groovy_datebase.groovy
import java.sql.*; 
import groovy.sql.Sql 

class databaseOperation {

	def connectDb(){
		def dbConnect = Sql.newInstance('jdbc:mysql://10.97.125.163:3306/big_testline', 
         'root', 'root', 'com.mysql.jdbc.Driver')
		println dbConnect
		return dbConnect
	}

	void selectSqlSample(){

		def sqlStr="select testline_name from testline_info"
		def dbConnect = connectDb()
		dbConnect.eachRow(sqlStr){
			tb->
			println tb.testline_name
		}
		dbConnect.close()

	}

	void insertSqlSample(){

		def insertsqlStr="""
		insert into test values("cbts1","1","2","3")
		"""
		def dbConnect = connectDb()
		dbConnect.execute(insertsqlStr)
		dbConnect.commit()
		dbConnect.close()

	}



}


	void main() {
		db = new databaseOperation()
		println "=============="
		db.selectSqlSample()


		// println(databaseOperationCLass.selectSqlSample());

	} 

main()





