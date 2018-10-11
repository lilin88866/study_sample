

def busyExecutors = Jenkins.instance.computers
                               .collect { 
                                 c -> c.executors.findAll { executor->executor.isBusy() }
                               }
                               .flatten() // reminder: transforms list(list(executor)) into list(executor)

busyExecutors.each { e -> 
       executor = e.getName()
       if(executor.count("GIT_TRUNK_Control_master")==1)
       {
           job=executor.split("executing|#")[2].trim()
           buildid=executor.split("#|/")[2].trim().toInteger()

           for(item in Hudson.instance.items)
           {
               if(item.name == job)
               {
                   testmode = item.getBuildByNumber(buildid).getActions(hudson.model.ParametersAction)[0].getParameter("TEST_MODE").getValue()
                 println testmode
                 if(testmode == "FT")
                 {
                      cancel=true
                 }
               }
           }
       }
   }