import jenkins.*
import jenkins.model.*
import hudson.*
import hudson.model.*



def jenkins = hudson.model.Hudson.instance

  
for(item in jenkins.items) 
{ 
  if (item.name.count("Trunk_New_SCT_Test_FT_FSIH_4PIPE3DSP_Job3_rep11")==1) // find jobs include Trunk_New_MT_Test_QT_
    {
        copyjob=item.name.replace("Trunk_New_SCT_Test_FT_FSIH_4PIPE3DSP_Job3_rep11","Trunk_New_SCT_Test_FT_FSIH_4PIPE3DSP_Job3_rep111") // change job name

        String configName = item.getConfigFile()
        String xmlContents = new File(configName).text
        String newXmlContents = xmlContents
        newXmlContents = newXmlContents.replace("<defaultValue>-A:args_sct_regressionlist_4pipe3dsp_fsih.txt -J:3</defaultValue>", "<defaultValue>-A:args_sct_regressionlist_4pipe3dsp_fsih.txt</defaultValue>")
        def xmlStream = new ByteArrayInputStream(newXmlContents.getBytes())
        Jenkins.instance.createProjectFromXML(copyjob, xmlStream)
    }
}