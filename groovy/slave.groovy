//https://javadoc.jenkins.io/hudson/slaves/DumbSlave.html

import hudson.model.*

nodes_list=Hudson.getInstance().getNodes()
println(nodes_list)


nodes_list=Hudson.getInstance().getLabel("RPCC_DOCKER")
println(nodes_list)

rpcc_node=[]
for (node in Hudson.getInstance().getNodes())
      {
        println("  Node: " + node.getLabelString())

        if (node.getLabelString() =="RPCC_DOCKER") {
        	rpcc_node.add(node.getNodeName)
        	
        }
        //rpcc_node.add(node.getNodeName)
}
println(rpcc_node)

//https://javadoc.jenkins-ci.org/jenkins/model/Jenkins.html
//https://javadoc.jenkins.io/hudson/slaves/DumbSlave.html
//https://javadoc.jenkins-ci.org/hudson/model/Computer.html
// watch the tied job on slaves
    def rpcc_node=""
    for (node in Hudson.getInstance().getNodes())
          {
            if (node.getDisplayName() =~ "eecloud") {
                jobs=""
                //rpcc_node=rpcc_node+node.getDisplayName()+node.getComputer().getTiedJobs()
                //https://javadoc.jenkins.io/hudson/slaves/DumbSlave.html
                //
                for(job in node.getComputer().getTiedJobs()) {
                    jobs=jobs+","+job
                }
               // print jobs
                 rpcc_node=rpcc_node+node.getDisplayName()+","+node.getComputer().isOffline()+","+node.getRootPath()+","+node.getNodeDescription()+jobs+"\n"
            }
    }
    print rpcc_node