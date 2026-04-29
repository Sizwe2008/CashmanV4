module com.example.cashman {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
   // requires net.synedra.validatorfx;
    //requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    
    requires com.almasb.fxgl.all;
    requires javafx.graphics;
    requires firebase.admin;
    requires com.google.auth.oauth2;
    requires com.google.auth;


    requires google.cloud.core.http;
    requires google.cloud.firestore;
    requires com.google.api.apicommon;
    requires google.cloud.core;
    requires java.desktop;
    requires org.apache.httpcomponents.httpcore;
    requires org.apache.httpcomponents.httpclient;
    requires org.json;
    requires java.annotation;
    requires spring.context;
    requires com.google.gson;
    requires smile.core;
    requires org.junit.jupiter.api;
    requires java.net.http;
    //requires junit;
    //requires smile.base;
    //requires org.junit.jupiter.api;
    opens com.example.cashman to javafx.fxml,com.google.firebase.firestore, google.cloud.firestore;


    exports com.example.cashman;

}