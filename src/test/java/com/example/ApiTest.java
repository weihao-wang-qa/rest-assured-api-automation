package com.example;
import static io.restassured.RestAssured.*;

import org.apache.http.util.Args;
import org.testng.annotations.Test;

import io.restassured.http.ContentType;

class BaseTest{


    
}



public class ApiTest{

   @Test
   public void testGET(){
   
    String response = given().
         queryParam("name", "张三").
     when().
         get("https://www.httpbin.org/get").
     then().
         statusCode(200).
         extract().path("args.name");
        
    System.out.println("name = [" + response + "]");
    System.out.println("length = " + response.length());
    
    }

  @Test
   public void testPost1(){
   
     given().
        contentType("application/x-www-form-urlencoded; charset=UTF-8").
        formParam("name", "张三").
        formParam("age", "21").
     when().
         post("http://www.httpbin.org/post").
     then().
         statusCode(200).
         log().all().
         extract().path("args.name");
    }


     @Test
   public void testPost2(){
     String text = "{\"name\":\"z3\"}";
     given().
        contentType(ContentType.JSON).
        body(text).
     when().
         post("http://www.httpbin.org/post").
     then().
         statusCode(200).
         log().all().
         extract().path("args.name");
        
    
    }
   


   }

