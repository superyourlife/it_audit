#!/bin/bash
# Author: Wuzhibin
# Author: Pengcheng Qiu
# Author: Shuai Peng
# Author: Wuxintong

# get current folder.
CMD_DIR=$(cd $(dirname $0); pwd)
cd "$CMD_DIR/.."
CURRENT_DIR=$(pwd)
CONF_DIR="$CURRENT_DIR/conf"

# get file name.
FILE_PATH="$CURRENT_DIR/lib"
files=$(ls "$FILE_PATH")
APP_NAME=""
for filename in $files
do
    APP_NAME=$filename
done

if [ -z "$APP_NAME" ]; then
    echo "Start failed APP_NAME not found."
    exit
fi

# get pid
PID_NUMBER=""
if [  -f "$CURRENT_DIR/application.pid" ]; then
    PID_NUMBER=$(cat $CURRENT_DIR/application.pid)
fi

tips() {
    echo "用法: sh server.sh [startup|shutdown|restart|status|tips]"
    echo "参数详解:"
    echo "   startup   (-o [options] 可选) (-a [args...] 可选，没有options时，不用加 -a)"
    echo "             注：核心指令 java [-options] -jar jarfile [args...]"
    echo "                 -o [options] => [-options]"
    echo "                 -a [args...] => [args...]"
    echo "             启动时会获取 KOCA_ENV_ARGS 环境变量值，放到[-options]中，-o 参数优先级 > 环境变量"
    echo "       示例1 sh server.sh startup -o -Xmx1024m -Xms1024m -a --server.port=9000"
    echo "       示例2 sh server.sh startup --server.port=9000"
    echo "       示例3 sh server.sh startup"
    echo ""
    echo "   shutdown  停止应用"
    echo "       示例1 sh server.sh shutdown"
    echo ""
    echo "   restart   重启应用，注：重启不会携带启动时添加的参数，需要重新手动添加"
    echo "       示例1 sh server.sh restart -o -Xmx1024m -Xms1024m -a --server.port=9000"
    echo "       示例2 sh server.sh restart --server.port=9000"
    echo "       示例3 sh server.sh restart"
    echo ""
    echo "   status    查看应用状态"
    echo "       示例1 sh server.sh status"
    echo ""
    echo "   tips      命令提示"
    echo "       示例1 sh server.sh tips"
}

startup(){
    #检查是否启动
    `check`
    APP_STATUS=$?
    if [[ $APP_STATUS -eq 1 ]]; then
        echo "App $APP_NAME already started pid is $PID_NUMBER"
        exit 0
    fi

    OPTION_ARGS=""
    ARGS=""

    #把 -o 后面的参数拼到 OPTION_ARGS 里，-a 及其他的拼到 ARGS 里
    flag="false"
    for i in "$@"; do
        if [[ $i == "startup" || $i == "restart" ]]; then
            continue
        fi

        if [ $i == "-o" ]; then
            flag=true
            continue
        elif [ $i == "-a" ]; then
            flag=false
            continue
        fi

        if [ "$flag" == "true" ]; then
            OPTION_ARGS="$OPTION_ARGS $i"
        else
            ARGS="$ARGS $i"
        fi
    done

    if [[  -f "$CONF_DIR/application.yml" || -f "$CONF_DIR/bootstrap.yml" ]]; then
        echo -e "Startup App $APP_NAME with args: $KOCA_ENV_ARGS $OPTION_ARGS $ARGS"
        nohup java \
        -server \
        $KOCA_ENV_ARGS \
        $OPTION_ARGS \
        -Dspring.config.location="$CONF_DIR/" \
        -Dkoca.config.location="config" \
        -Dlogging.config="$CONF_DIR/logback-spring.xml" \
        -Dspring.banner.location="file:$CONF_DIR/banner.txt" \
        -Duser.timezone=GMT+08 \
        -jar "$CURRENT_DIR/lib/$APP_NAME" \
        $ARGS \
        >./nohup.log 2>&1 &

        echo "App $APP_NAME starting ..."
        for i in {1..30}
        do
            sleep 2
            #检查是否启动
            `check`
            APP_STATUS=$?
            if [[ $APP_STATUS -eq 1 ]]; then
                echo "App $APP_NAME start success"
                exit 0
            fi
        done
        echo "App $APP_NAME start failed"
    else
        echo "App start failed configuration folder or files is not exist"
    fi
}

shutdown(){
    #检查是否启动
    `check`
    APP_STATUS=$?
    if [[ $APP_STATUS -eq 1 ]]; then
        echo "Shutdown App $MAIN_CLASS pid is $PID_NUMBER"
        kill -9 $PID_NUMBER
        rm -rf $CURRENT_DIR/application.pid
    else
        echo "App $APP_NAME is not start"
    fi
}

restart(){
    echo "Restart App $APP_NAME"
    shutdown
    sleep 1
    startup $@
}

status(){
    `check`
    APP_STATUS=$?
    if [[ $APP_STATUS -eq 1 ]]; then
        echo "App $APP_NAME is running pid is $PID_NUMBER"
    else
	   echo "App $APP_NAME is stopped"
    fi
}

check() {
    if [  -f "$CURRENT_DIR/application.pid" ]; then
        PID_NUMBER=$(cat $CURRENT_DIR/application.pid)
        if [ ! $(ps aux | awk '{print $2}'| grep -w $PID_NUMBER) ];then
            return 0
        fi
        return 1
    fi
    return 0
}

case $1 in
startup)
  startup $@
  ;;

shutdown)
  shutdown
  ;;

restart)
  restart $@
  ;;

status)
  status
  ;;

*)
  tips
  ;;
esac