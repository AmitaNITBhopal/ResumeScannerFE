package com.amita.ResumeScannerFE;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages={"controller"})
@ComponentScan(basePackages={"model"})
public class ResumeScannerFeApplication {

	public static void main(String[] args) {
		SpringApplication.run(ResumeScannerFeApplication.class, args);
	}

}
