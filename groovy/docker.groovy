node ('s245')
{
    if (force_rebuild == 'false') {
        start = System.currentTimeMillis()
        docker.image('registry.tdlte.ulphy/ulphy/sct:1.7-git').inside ("--entrypoint='' -u 0") {
            sh 'cd /home/tdlte-tester; time python /home/tdlte-tester/update_env.py'
        }
        if( System.currentTimeMillis() - start < 60000) return
    }

    docker.image('registry.tdlte.ulphy/ulphy/vectorcommiter:v0.3').inside ('-v /var/run/docker.sock:/var/run/docker.sock -u 0'){
        sh ('''
            cd /home/tdlte-tester;
            sed -i "s/UPDATE_SHORTERM \\b[0-9]\\+/UPDATE_SHORTERM `date \'+%Y%m%d\'`/g" Dockerfile;
            make build;
            make push;
        ''') 
    }
}