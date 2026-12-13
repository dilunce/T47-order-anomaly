package com.t47.anomaly.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Knife4j / OpenAPI 文档信息。
 *
 * <p>不配置的话，文档首页会显示默认的 "OpenAPI definition"，看不出项目；
 * 配了之后首页显示项目名、版本和说明，答辩演示时更直观。</p>
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI t47OpenApi() {
        return new OpenAPI().info(new Info()
                .title("T47 AI 订单异常识别助手 API")
                .version("1.0.0")
                .description("JavaWeb 课程期末项目：订单异常标注、人工核实、处理与统计。")
                .contact(new Contact().name("T47 小组")));
    }
}
