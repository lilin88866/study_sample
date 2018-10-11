import jenkins.*
import jenkins.model.*
import hudson.*
import hudson.model.*

for(j in hudson.model.Hudson.instance.getProjects()) 
{
    jobname=j.getDisplayName()
    if (jobname.count("TL16_PT_")==1) // delete all jobs include TL16_PT_
    {
        println jobname
        j.delete()
    }
}