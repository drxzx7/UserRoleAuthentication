package com.data.userRoleAuthentication.ExceptionHandling;

public class UserNameNotFoundException extends RuntimeException {
			public UserNameNotFoundException(String message){
				super(message);
			}
}
