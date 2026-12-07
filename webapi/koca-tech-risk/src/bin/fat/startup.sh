#!/bin/bash
# Author: Wuzhibin
# Author: Pengcheng Qiu
# Author: Shuai Peng
# Author: Wuxintong

CMD_DIR=$(cd $(dirname $0); pwd)
cd $CMD_DIR
sh server.sh startup $@