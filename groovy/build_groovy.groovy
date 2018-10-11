    switch (TEST_MODE) {
    case 'QT': return ['2cell8pipefsmr4uldsp', '2cell4pipefsmr4uldsp','3cell4pipefsmr4uldsp','4pipefsmr4uldsp','8pipefsmr4uldsp','fsmr4mmimo','1pipefsmr4uldsp','2pipefsmr4uldsp','2cell1pipefsmr4uldsp','2cell2pipefsmr4uldsp']
    case 'FT': return ['2cell4pipefsmr4uldsp','2cell8pipefsmr4uldsp','3cell4pipefsmr4uldsp', '4pipefsmr4uldsp','8pipefsmr4uldsp','2cell8pipefsmr4uldspcomp','fsmr4mmimo','1pipefsmr4uldsp','2pipefsmr4uldsp','2cell1pipefsmr4uldsp','2cell2pipefsmr4uldsp']
}


if (TEST_MODE=='QT') 
    if (deployment == "8pipefsmr4uldsp") return ["Job1"]
    else if (deployment in ["2cell8pipefsmr4uldsp", "8pipefsmr4uldsp"]) return ["Job1", "Job2", "Job3"]
    else return
else
    if (deployment == "8pipefsmr4uldsp") return ["Job1","Job2"]
    else if (deployment == "2cell8pipefsmr4uldsp") return ["Job1", "Job2", "Job3"]
    else return




//format: param['deployment'] = [['JobNum', ['BTSTags'], ['BTSType']]]
//All options JobNum, BTSTags, BTSType are optional

private void setFsmfParam(LinkedHashMap map, String defTags) {
    def param = [:]
    param['2pipe2dsp'] = [['']]
    param['new4Rx2Cell'] = [['']]
    param['supercell'] = [['']]
    buildMap(param, map, 'fsmf', defTags, 'FSMF')
}

private void setFsihParam(LinkedHashMap map, String defTags) {
    def param = [:]
    param['4pipe3dsp'] = [['Job1'], ['Job2']]
    param['8pipe3dsp'] = [['Job1'], ['Job2']]
    param['new8Rx3Cell'] = [['']]
    buildMap(param, map, 'fsih', defTags, 'FSIH')
}

private void setFzmParam(LinkedHashMap map, String defTags) {
    def param = [:]
    param['fzm2pipe'] = [['Job1'], ['Job2']]
    param['fzm2cell'] = [['']]
    param['fzmonedsp2cell'] = [['']]
    param['fzm2cellonedspasym'] = [['']]
    param['fzm2pipeasym']=[['']]
    buildMap(param, map, 'fzm', defTags, 'FZM')
}

private void setFsmr4Param(LinkedHashMap map, String defTags) {
    def param = [:]
    param['4pipefsmr4uldsp'] = [['Job1']]
    param['8pipefsmr4uldsp'] = [['Job1'], ['Job2'], ['Job3']]
    param['2cell8pipefsmr4uldsp'] = [['Job1'], ['Job2'], ['Job3']]
    param['2cell4pipefsmr4uldsp'] = [['']]
    param['3cell4pipefsmr4uldsp'] = [['']]
    param['1pipefsmr4uldsp'] = [['']]
    param['2pipefsmr4uldsp'] = [['']]
    param['2cell1pipefsmr4uldsp'] = [['']]
    param['2cell2pipefsmr4uldsp'] = [['']]
    param['3cell1poolfsmr4uldsp'] = [['Job1'], ['Job2'], ['Job3']]
    param['fsmr4mmimo'] = [['', 'TWOBOARD, Trunk']]
    buildMap(param, map, 'fsmr4', defTags, 'FSMR4')
}

private void setMTParam(LinkedHashMap map, String defTags) {
    def param = [:]
    param['FSMR3'] = [['Job1', '', 'FSIH'], ['Job2', '', 'FSIH']]
    param['FSMR4'] = [['Job1', '', 'FSMR4'], ['Job2', '', 'FSMR4']]
    param['FZM'] = [['', 'MT,Trunk', 'FZM']]
    param['FZMASYMDSP'] = [['', 'MT,Trunk', 'FZM']]
    buildMap(param, map, 'mt', defTags, '')
}

private void setFsmfParamFT(LinkedHashMap map, String defTags) {
    def param = [:]
    param['2pipe2dsp'] = [['Job1'], ['Job2'], ['Job3']]
    param['8Rx2Cell'] = [['']]
    param['new4Rx2Cell'] = [['Job1'], ['Job2']]
    buildMap(param, map, 'fsmf', defTags, 'FSMF')
}

private void setFsihParamFT(LinkedHashMap map, String defTags) {
    def param = [:]
    param['1pipe2dsp'] = [['']]
    param['2pipe3dsp'] = [['']]
    param['4pipe3dsp'] = [['Job1'], ['Job2'], ['Job3']]
    param['8pipe3dsp'] = [['Job1'], ['Job2'], ['Job3']]
    param['new8Rx3Cell'] = [['']]
    param['supercell'] = [['Job1'], ['Job2']]
    buildMap(param, map, 'fsih', defTags, 'FSIH')
}

private void setFzmParamFT(LinkedHashMap map, String defTags) {
    def param = [:]
    param['fzm1pipe']=[['']]
    param['fzm1pipeasym']=[['']]
    param['fzm2pipe'] = [['Job1'], ['Job2'], ['Job3'], ['Job4']]
    param['fzm2cell'] = [['']]
    param['fzmonedsp2cell'] = [['Job1'], ['Job2']]
    param['fzm2cellonedspasym'] = [['']]
    param['fzmonedsp2cell1pipe'] = [['']]
    param['fzm2pipeasym']=[['Job1'], ['Job2'], ['Job3'], ['Job4']]
    buildMap(param, map, 'fzm', defTags, 'FZM')
}

private void setFsmr4ParamFT(LinkedHashMap map, String defTags) {
    def param = [:]
    param['2cell4pipefsmr4uldsp']=[['']]
    param['2cell8pipefsmr4uldsp']=[['Job1'], ['Job2'], ['Job3']]
    param['3cell4pipefsmr4uldsp']=[['']]
    param['4pipefsmr4uldsp']=[['']]
    param['8pipefsmr4uldsp']=[['Job1'], ['Job2']]
    param['2cell8pipefsmr4uldspcomp']=[['']]
    param['1pipefsmr4uldsp'] = [['']]
    param['2pipefsmr4uldsp'] = [['']]
    param['2cell1pipefsmr4uldsp'] = [['']]
    param['2cell2pipefsmr4uldsp'] = [['']]
    param['3cell1poolfsmr4uldsp'] = [['Job1'], ['Job2']]
    param['fsmr4mmimo']=[['', 'TWOBOARD, Trunk']]
    buildMap(param, map, 'fsmr4', defTags, 'FSMR4')
}

private void setMTParamFT(LinkedHashMap map, String defTags) {
    def param = [:]
    param['FSMR3'] = [['Job1', '', 'FSIH'], ['Job2', '', 'FSIH'], ['Job3', '', 'FSIH'], ['Job4', '', 'FSIH']]
    param['FSMR4'] = [['', '', 'FSMR4']]
    param['FZM'] = [['Job1', 'MT,Trunk', 'FZM'], ['Job2', 'MT,Trunk', 'FZM']]
    param['FZMASYMDSP'] = [['Job1', 'MT,Trunk', 'FZM'], ['Job2', 'MT,Trunk', 'FZM']]
    buildMap(param, map, 'mt', defTags, '')
}

private void buildMap(LinkedHashMap deployment, LinkedHashMap map, String dep, String defTags, String defBTStype) {
    count = 1
    for (e in deployment) {
            for (t in e.value) {
                map[dep+'_deployment' + count] = e.key
                map[dep+'_JOB' + count] = t[0]
                if(t[1] == null || t[1] == ''){
                    map[dep+'_TAGS' + count] = defTags
                }else{
                    map[dep+'_TAGS' + count] = t[1]
                }

                if(t[2] == null || t[2] == ''){
                    map[dep+'_BTSTYPE' + count] = defBTStype
                }else{
                    map[dep+'_BTSTYPE' + count] = t[2]
                }

                count++
            }
    }

    map[dep+'_total'] = count - 1
}

def map=[:]
if(TEST_MODE == "QT"){
    defTags = 'QT, Trunk'
    setMTParam(map, defTags )
    setFsmfParam(map, defTags )
    setFsihParam(map, defTags )
    setFsmr4Param(map, defTags )
    setFzmParam(map, defTags )
}else{
    defTags = 'FT, Trunk'
    setMTParamFT(map, defTags)
    setFsmfParamFT(map, defTags)
    setFsihParamFT(map, defTags)
    setFsmr4ParamFT(map, defTags)
    setFzmParamFT(map, defTags)
}

return map