import jenkins.model.Jenkins
import hudson.model.Job
import jenkins.model.BuildDiscarderProperty
import hudson.tasks.LogRotator
// 遍历所有的任务
Jenkins.instance.allItems(Job).each { job ->
if ( job.isBuildable() && job.supportsLogRotator() && job.getProperty(BuildDiscarderProperty) == null) {
    println " \"${job.fullDisplayName}\" 处理中"
    job.addProperty(new BuildDiscarderProperty(new LogRotator (3, 3, 3, 3)))
    println "$job.name 已更新"
}
}
return;