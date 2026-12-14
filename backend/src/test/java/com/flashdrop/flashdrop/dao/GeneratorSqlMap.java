package com.flashdrop.flashdrop.dao;

import org.mybatis.generator.api.MyBatisGenerator;
import org.mybatis.generator.config.Configuration;
import org.mybatis.generator.config.xml.ConfigurationParser;
import org.mybatis.generator.internal.DefaultShellCallback;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class GeneratorSqlMap {

    public void generator() throws Exception {
        List<String> warnings = new ArrayList<>();
        File configFile = new File("src/main/resources/generatorConfig.xml");

        ConfigurationParser cp = new ConfigurationParser();
        Configuration config = cp.parseConfiguration(configFile);
        warnings.addAll(cp.getWarnings());

        DefaultShellCallback callback = new DefaultShellCallback();
        MyBatisGenerator myBatisGenerator = new MyBatisGenerator.Builder()
                .withConfiguration(config)
                .withShellCallback(callback)
                .build();
        warnings.addAll(myBatisGenerator.generateAndWrite());

        warnings.forEach(System.out::println);
    }

    public static void main(String[] args) {
        try {
            GeneratorSqlMap generatorSqlMap = new GeneratorSqlMap();
            generatorSqlMap.generator();
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }
}