// groovy_for.groovy
list=["1",2,3,4,"5"]

for(i  in list) {
	println i
}
list.each{
	// println it
	it-> println it
}
i=0
// while(i<10) {
// 	i=i+1
// 	list.eachWithIndex{
// 		i,it->
// 		println $i+it
// 	}
// 	// for (i in list){
// 	// 	println i 
// 	// }

// }

def mp=["":""]
mp=["1":"a","2":"b"]
println mp.keySet()
println mp.values()
mp.each{
	
	println it
	// println it.keySet()
}