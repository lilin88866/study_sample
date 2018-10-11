def busyExecutors = Jenkins.instance.computers
                                .collect {
                                  c -> c.executors.findAll { it.isBusy() }
                                }
                                .flatten()
println busyExecutors.size()

if ( busyExecutors.size() == 0) {
	println "rastart jenkins ... ..."
	new File("rastart.txt").withPrintWriter {
    out ->
      out.println("rastart=true")
      return 0
}
	
} else {
	new File("rastart.txt").withPrintWriter {
    out ->
      out.println("rastart=false")
    }
  return 1
	println busyExecutors.size()+"job is running, waiting for job finish ... ..."
}