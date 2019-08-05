#!/usr/bin/expect -f
set ip "10.0.0.123"
set username "root"
set mypassword "123456"
set timeout 10
 
spawn ssh $username@$ip
expect {
    "*yes/no" { send "yes\r"; exp_continue}
    "*password:" { send "$mypassword\r" }
}
interact




#!/usr/bin/expect -f
# Usage: expect xscp a b c

set timeout 10
set source [lindex $argv 0]
set target [lindex $argv 1]
set passwd [lindex $argv 2]

spawn scp $source $target

expect {
    "(yes/no)?" {
        send "yes\n"
        expect "password:"
        send "$passwd\n"
    }
    "password:" {
        send "$passwd\n"
    }
}

interact