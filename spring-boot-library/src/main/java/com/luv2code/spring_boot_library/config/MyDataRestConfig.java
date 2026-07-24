package com.luv2code.spring_boot_library.config;


import com.luv2code.spring_boot_library.entity.Book;
import com.luv2code.spring_boot_library.entity.Message;
import com.luv2code.spring_boot_library.entity.Review;
import org.springframework.context.annotation.Configuration;

import org.springframework.data.rest.core.config.RepositoryRestConfiguration;
import org.springframework.data.rest.webmvc.config.RepositoryRestConfigurer;
import org.springframework.http.HttpMethod;
import org.springframework.web.servlet.config.annotation.CorsRegistry;

@Configuration
public class MyDataRestConfig implements RepositoryRestConfigurer {

    private String theAllowedOrigins = "https://localhost:3000";


    public void configureRepositoryRestConfiguration(RepositoryRestConfiguration config ,
                                                     CorsRegistry cores) {

        HttpMethod[] theUnsupportedAction ={HttpMethod.POST ,HttpMethod.DELETE,
                HttpMethod.PUT ,HttpMethod.PATCH };



        config.exposeIdsFor(Book.class);
        disableHttpMethods(Book.class,config,theUnsupportedAction);



        config.exposeIdsFor(Review.class);
        disableHttpMethods(Review.class,config,theUnsupportedAction);


        config.exposeIdsFor(Message.class);
        disableHttpMethods(Message.class,config,theUnsupportedAction);

        /*Config.getBasePath()*/
        cores.addMapping(config.getBasePath()+"/**")
                .allowedOrigins(theAllowedOrigins);
    }

    private void disableHttpMethods(Class theClass,
                                    RepositoryRestConfiguration config,
                                    HttpMethod[] theUnsupportedAction) {
        config.getExposureConfiguration()
                .forDomainType(theClass)
                .withItemExposure((metdata, httpMethods) ->
                        httpMethods.disable(theUnsupportedAction))
                .withCollectionExposure((metdata, httpMethods) ->
                        httpMethods.disable(theUnsupportedAction));

    }


}
