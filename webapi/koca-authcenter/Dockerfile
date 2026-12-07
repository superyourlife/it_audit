# 基础镜像
FROM openjdk:8u282-jre
# 创建变量，供外部传参
ARG FILENAME=''
# 创建环境变量，取值所传入参数
ENV MODULENAME ${FILENAME}
# 开放容器对外端口
EXPOSE 8080
# 在容器下创建目录
RUN mkdir -p /opt/application
# 将本地压缩包复制解压到容器下新建目录
ADD $FILENAME-bin.tar.gz /opt/application/
# 统一目录名称
RUN mv /opt/application/$FILENAME /opt/application/koca
# 指定工作目录
WORKDIR /opt/application/koca
# 可定义程序启动环境变量
ENV APP_ARGS=''
# 配置容器启动命令，即启动后台服务
CMD java \ 
    -server \
    -Dserver.port=8080 \
    -Duser.timezone=Asia/Shanghai \
    -Dspring.config.location="conf/" \
    -Dkoca.config.location="config" \
    -Dlogging.config="conf/logback-spring.xml" \
    -Dspring.banner.location="file:conf/banner.txt" \
    -jar "lib/$MODULENAME-assembly.jar" \
    $APP_ARGS