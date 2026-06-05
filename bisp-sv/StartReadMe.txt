## 平台简介
河南地市自建应用平台提供给地市的项目脚手架。
该项目无缝对接地市应用平台，总部长期支持，按照要求开发，还会能持续升级系统，解锁新特性与新功能。
* 前端采用Vue、Element UI。
* 后端采用Spring Boot lombok mybatis-plus hutool
需要自己IDEA环境安装lombok插件，安装方法不难，百度可知。

## 平台适配步骤
一、修改 **pom.xml** 文件：
1.  修改 <artifactId>bisp-sv</artifactId>  bisp-sv为你的项目名称，根据业务进行修改
    例如：郑州网格通项目，可以修改为：<artifactId>zzgrid-sv</artifactId>
2.  修改  <name>地市自建应用示例工程</name>  修改成自己的项目名称
3.  修改  <finalName>bisp-sv</finalName>  参照一、1 进行修改
