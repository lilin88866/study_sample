import hudson.model.*
 
 
disableChildren(Hudson.instance.items)
 
def disableChildren(items) {
  for (item in items) {
    if(item.name=="UTE_CLOUD_CI_UPDATE_HRANLIB") {
         item.disabled=true
      item.save()
      println(item.name)
    }

    }
}