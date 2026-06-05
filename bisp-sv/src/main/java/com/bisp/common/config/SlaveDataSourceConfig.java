//package com.bisp.common.config;
//
//import com.alibaba.druid.filter.config.ConfigTools;
//import com.alibaba.druid.pool.DruidDataSource;
//import org.apache.ibatis.session.SqlSessionFactory;
//import org.mybatis.spring.SqlSessionFactoryBean;
//import org.mybatis.spring.annotation.MapperScan;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Qualifier;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
//import org.springframework.jdbc.datasource.DataSourceTransactionManager;
//
//import javax.sql.DataSource;
//
//@Configuration
//// 扫描 Mapper 接口并容器管理
//@MapperScan(basePackages = SlaveDataSourceConfig.PACKAGE, sqlSessionFactoryRef = "slaveSqlSessionFactory")
//public class SlaveDataSourceConfig {
//
//    private static final Logger logger = LoggerFactory.getLogger(MasterDataSourceConfig.class);
//
//    //mapper接口文件的存放目录 精确到 slave目录，以便跟其他数据源隔离
//    static final String PACKAGE = "com/bisp/*/slave/dao";
//    static final String MAPPER_LOCATION = "classpath:mapper/slave/*.xml";
//
//    @Value("${spring.datasource.druid.slave.url}")
//    private String url;
//
//    @Value("${spring.datasource.druid.slave.username}")
//    private String user;
//
//    @Value("${spring.datasource.druid.slave.password}")
//    private String password;
//
//    @Value("${spring.datasource.druid.slave.driver-class-name}")
//    private String driverClass;
//
//    @Value("${spring.datasource.druid.slave.connect-properties.config.decrypt.key}")
//    private String publicKey;
//
//
//    @Bean(name="slaveDataSource")
//    public DataSource slaveDataSource() {
//        DruidDataSource dataSource = new DruidDataSource();
//        dataSource.setDriverClassName(driverClass);
//        dataSource.setUrl(url);
//        dataSource.setUsername(user);
//        try {
//            password = ConfigTools.decrypt(publicKey, password);
//        } catch (Exception e) {
//            logger.error("密文解密失败" ,e.getMessage());
//            return null;
//        }
//        dataSource.setPassword(password);
//        return dataSource;
//    }
//
//
//    @Bean
//    public DataSourceTransactionManager slaveTransactionManager(@Qualifier("slaveDataSource") DataSource slaveDataSource) {
//        return new DataSourceTransactionManager(slaveDataSource);
//    }
//
//
//    @Bean
//    public SqlSessionFactory slaveSqlSessionFactory(@Qualifier("slaveDataSource") DataSource slaveDataSource)
//            throws Exception {
//        final SqlSessionFactoryBean sessionFactory = new SqlSessionFactoryBean();
//        sessionFactory.setDataSource(slaveDataSource);
//        sessionFactory.setMapperLocations(new PathMatchingResourcePatternResolver()
//                .getResources(SlaveDataSourceConfig.MAPPER_LOCATION));
//        return sessionFactory.getObject();
//    }
//}
