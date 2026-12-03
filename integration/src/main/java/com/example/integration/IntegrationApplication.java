package com.example.integration;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.annotation.Gateway;
import org.springframework.integration.annotation.IntegrationComponentScan;
import org.springframework.integration.annotation.MessagingGateway;
import org.springframework.integration.core.GenericHandler;
import org.springframework.integration.core.GenericSelector;
import org.springframework.integration.dsl.DirectChannelSpec;
import org.springframework.integration.dsl.IntegrationFlow;
import org.springframework.integration.dsl.MessageChannels;
import org.springframework.integration.file.dsl.Files;
import org.springframework.integration.file.transformer.FileToStringTransformer;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.io.File;

@SpringBootApplication
public class IntegrationApplication {

    public static void main(String[] args) {
        SpringApplication.run(IntegrationApplication.class, args);
    }


}

@Controller
@ResponseBody
class RequestsController {

//    private final MessageChannel requestsChannel;
    private final StringsClient stringsClient ;

    RequestsController(StringsClient stringsClient) {
        this.stringsClient = stringsClient;
    }

//    RequestsController(@Qualifier(IntegrationConfiguration.STRINGS_CHANNEL) MessageChannel requestsChannel) {
//        this.requestsChannel = requestsChannel;
//    }

    @GetMapping("/")
    void request(@RequestParam String query) {
        var msg = MessageBuilder
                .withPayload(query)
                .setHeader("best-conference", "YOW!")
                .build();
        this.stringsClient.process("hiiiiiiiiiiyow!");
//        this.requestsChannel.send(msg);
    }
}

@MessagingGateway
interface StringsClient {

    @Gateway(requestChannel = IntegrationConfiguration.STRINGS_CHANNEL)
    void process(String message);
}

@IntegrationComponentScan
@Configuration
class IntegrationConfiguration {

    static final String STRINGS_CHANNEL = "in";

    @Bean
    IntegrationFlow fileToStringIntegrationFlow(@Value("file://${HOME}/Desktop/in") File inFile,
                                                @Qualifier(STRINGS_CHANNEL) MessageChannel strings) {
        var in = Files.inboundAdapter(inFile).autoCreateDirectory(true);
        return IntegrationFlow
                .from(in)
                .transform(new FileToStringTransformer())
                .channel(strings)
                .get();
    }

    @Bean(STRINGS_CHANNEL)
    DirectChannelSpec stringChannel() {
        return MessageChannels.direct();
    }

    @Bean
    IntegrationFlow fileToConsoleIntegrationFlow(
            @Qualifier(STRINGS_CHANNEL) MessageChannel in,
//
            @Value("file://${HOME}/Desktop/out") File outFile
    ) {
//        var in = Files.inboundAdapter(inFile).autoCreateDirectory(true);
        var out = Files.outboundAdapter(outFile)
                .autoCreateDirectory(true);
        return IntegrationFlow
                .from(in)
                .handle((GenericHandler<String>) (payload, headers) -> {
                    IO.println("======");
                    IO.println("processing " + payload + "  with headers ");
                    headers.forEach((k, v) -> IO.println(k + "=" + v));
                    return payload;
                })
//                .transform( )

                .filter(String.class, new GenericSelector<String>() {
                    @Override
                    public boolean accept(String source) {
                        return source.contains("the");
                    }
                })

                .handle(out)
                .get();
    }

}