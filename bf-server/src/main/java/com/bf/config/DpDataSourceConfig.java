package com.bf.config;

import com.alibaba.druid.pool.DruidDataSource;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.config.GlobalConfig;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.spring.MybatisSqlSessionFactoryBean;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionTemplate;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import javax.sql.DataSource;

@Configuration
@MapperScan(basePackages = "com.bf.mapper.dp_mapper", sqlSessionFactoryRef = "dpSqlSessionFactory")
public class DpDataSourceConfig {

    @Value("${sky.datasource.hmdp.driver-class-name}")
    private String driverClassName;
    @Value("${sky.datasource.hmdp.url}")
    private String url;
    @Value("${sky.datasource.hmdp.username}")
    private String username;
    @Value("${sky.datasource.hmdp.password}")
    private String password;

    @Bean(name = "dpDataSource")
    public DataSource dpDataSource() {
        DruidDataSource ds = new DruidDataSource();
        ds.setDriverClassName(driverClassName);
        ds.setUrl(url);
        ds.setUsername(username);
        ds.setPassword(password);
        return ds;
    }

    @Bean(name = "dpSqlSessionFactory")
    public SqlSessionFactory dpSqlSessionFactory(
            @Qualifier("dpDataSource") DataSource dataSource,
            MybatisPlusInterceptor interceptor) throws Exception {
        MybatisSqlSessionFactoryBean factory = new MybatisSqlSessionFactoryBean();
        factory.setDataSource(dataSource);
        factory.setMapperLocations(
                new PathMatchingResourcePatternResolver().getResources("classpath:mapper/VoucherMapper.xml"));
        factory.setTypeAliasesPackage("com.bf.entity.dp_entity");

        MybatisConfiguration configuration = new MybatisConfiguration();
        configuration.setMapUnderscoreToCamelCase(true);
        factory.setConfiguration(configuration);

        GlobalConfig globalConfig = new GlobalConfig();
        GlobalConfig.DbConfig dbConfig = new GlobalConfig.DbConfig();
        dbConfig.setIdType(com.baomidou.mybatisplus.annotation.IdType.AUTO);
        globalConfig.setDbConfig(dbConfig);
        factory.setGlobalConfig(globalConfig);

        factory.setPlugins(interceptor);
        return factory.getObject();
    }

    @Bean(name = "dpSqlSessionTemplate")
    public SqlSessionTemplate dpSqlSessionTemplate(
            @Qualifier("dpSqlSessionFactory") SqlSessionFactory sqlSessionFactory) {
        return new SqlSessionTemplate(sqlSessionFactory);
    }
}
