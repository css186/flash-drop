package com.flashdrop.flashdrop;

import com.alibaba.fastjson2.JSON;
import com.flashdrop.flashdrop.dao.domain.DropOrder;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@MapperScan("com.flashdrop.flashdrop.dao.mappers")
@ComponentScan(basePackages = {"com.flashdrop"})
public class FlashdropApplication {

	public static void main(String[] args) {
		SpringApplication.run(FlashdropApplication.class, args);
	}

}
