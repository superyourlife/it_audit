---
name: thinjar-pom-config
description: KOCA ThinJar POM 配置，涵盖 spring-boot-maven-plugin、maven-antrun-plugin 和 maven-assembly-plugin 配置。
---

## ThinJar POM 配置

### 完整插件配置

```xml
<build>
  <plugins>
    <!-- 1. maven-jar-plugin：排除配置文件 -->
    <plugin>
      <groupId>org.apache.maven.plugins</groupId>
      <artifactId>maven-jar-plugin</artifactId>
      <configuration>
        <archive>
          <manifest>
            <addDefaultImplementationEntries>true</addDefaultImplementationEntries>
            <addDefaultSpecificationEntries>true</addDefaultSpecificationEntries>
          </manifest>
        </archive>
      </configuration>
      <executions>
        <execution>
          <id>plain-jar</id>
          <phase>package</phase>
          <configuration>
            <excludes>
              <exclude>config/**</exclude>
              <exclude>*.yml</exclude>
              <exclude>logback-spring.xml</exclude>
              <exclude>banner.txt</exclude>
            </excludes>
            <classifier>bootapp</classifier>
          </configuration>
          <goals>
            <goal>jar</goal>
          </goals>
        </execution>
      </executions>
    </plugin>

    <!-- 2. maven-antrun-plugin：生成classpath索引 -->
    <plugin>
      <groupId>org.apache.maven.plugins</groupId>
      <artifactId>maven-antrun-plugin</artifactId>
      <version>3.0.0</version>
      <executions>
        <execution>
          <id>write-classpath</id>
          <phase>package</phase>
          <configuration>
            <target>
              <property name="runtime_classpath" refid="maven.runtime.classpath"/>
              <jar destfile="${project.build.directory}/${project.artifactId}-${project.version}-bootapp.jar" update="true">
                <manifest>
                  <attribute name="Koca-Thin-Classpath" value="${runtime_classpath}"/>
                </manifest>
              </jar>
            </target>
          </configuration>
          <goals>
            <goal>run</goal>
          </goals>
        </execution>
      </executions>
    </plugin>

    <!-- 3. spring-boot-maven-plugin：使用自定义Layout -->
    <plugin>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-maven-plugin</artifactId>
      <configuration>
        <!-- 依赖包外置，include不存在的依赖 -->
        <includes>
          <include>
            <groupId>not.exists.groupId</groupId>
            <artifactId>not.exists.artifactId</artifactId>
          </include>
        </includes>
      </configuration>
      <executions>
        <execution>
          <id>default</id>
          <phase>package</phase>
          <configuration>
            <classifier>bootapp</classifier>
          </configuration>
          <goals>
            <goal>build-info</goal>
            <goal>repackage</goal>
          </goals>
        </execution>
      </executions>
      <!-- 引入自定义Layout -->
      <dependencies>
        <dependency>
          <groupId>szkingdom.yf.koca.base</groupId>
          <artifactId>koca-boot-thin-layout</artifactId>
          <version>${koca-thin-layout-version}</version>
        </dependency>
      </dependencies>
    </plugin>

    <!-- 4. maven-assembly-plugin：打包发布 -->
    <plugin>
      <groupId>org.apache.maven.plugins</groupId>
      <artifactId>maven-assembly-plugin</artifactId>
      <version>3.1.0</version>
      <executions>
        <execution>
          <phase>package</phase>
          <goals>
            <goal>single</goal>
          </goals>
        </execution>
      </executions>
      <configuration>
        <descriptors>
          <descriptor>src/assembly/assembly_thin.xml</descriptor>
        </descriptors>
        <outputDirectory>target</outputDirectory>
      </configuration>
    </plugin>
  </plugins>
</build>
```

### 打包流程说明

所有插件在 package 阶段执行：

1. **maven-jar-plugin**：排除 Spring Boot 配置文件，这些文件单独放在配置目录
2. **maven-antrun-plugin**：将 classpath 写入 MANIFEST.MF 的 `Koca-Thin-Classpath`
3. **spring-boot-maven-plugin**：重写 jar 包，自定义 Layout 生效，Launcher 类被替换
4. **maven-assembly-plugin**：将配置文件、依赖包、启动 jar 包等按规范打包成 tar.gz

### 关键配置项

| 配置项 | 说明 |
|--------|------|
| classifier | bootapp，区分普通jar和可执行jar |
| includes | 配置不存在的依赖，实现依赖包外置 |
| Koca-Thin-Classpath | MANIFEST中的依赖索引 |
| koca-boot-thin-layout | 自定义Layout依赖 |
