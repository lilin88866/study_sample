import jenkins.*
import jenkins.model.*
import hudson.*
import hudson.model.*

def jenkins = hudson.model.Hudson.instance
for(item in jenkins.items) 
{ 
    if (item.name.count("Trunk_New_MT_Test_QT_")==1) // find jobs include Trunk_New_MT_Test_QT_
    {
        println item.name
        copyjob=item.name.replace("Trunk","TL16") // change job name
        println copyjob
        job = jenkins.copy(item,copyjob) // copy job
        job.save()
    }
}