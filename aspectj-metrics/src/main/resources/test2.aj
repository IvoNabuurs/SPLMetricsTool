package com.example;

public aspect SampleAspect {
    declare precedence : SampleAspect, *;
    declare warning : execution(* com.example..*.*(..)) : "Wildcard test";

    pointcut allServiceMethods() : execution(* com.example.service+.*(..));
}
//Total LOC           : 6
//AspectJ LOC         : 6
//Nr of Aspects       : 1
//Nr of Advice        : 0
//Nr of Before Advice : 0
//Nr of Around Advice : 0
//Nr of After Advice  : 0
//Nr of Pointcuts     : 1
//Nr of ITDs          : 2
//Nr of Field ITDs    : 0
//Nr of Method ITDs   : 0
//Nr of Declare ITDs  : 2 