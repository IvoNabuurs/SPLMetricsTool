public abstract aspect GeneralPolicy {
    protected abstract pointcut warnAbout();

    declare warning: warnAbout(): "Warning...";
}

public aspect MyAppPolicy extends GeneralPolicy {
    protected pointcut warnAbout():
        call(* *.myMethod(..)) || call(* *.myMethod2());
}
//Total LOC                : 8
//AspectJ LOC              : 8
//Nr of Aspects            : 2
//Nr of Abstract Aspects   : 1
//Nr of Extending Aspects  : 1
//Nr of Advice             : 0
//Nr of Before Advice      : 0
//Nr of Around Advice      : 0
//Nr of After Advice       : 0
//Nr of Pointcuts          : 2
//Nr of Abstract Pointcuts : 1
//Nr of ITDs               : 1
//Nr of Field ITDs         : 0
//Nr of Method ITDs        : 0
//Nr of Declare ITDs       : 1
//Nr of Precedence ITDs    : 0
//Nr of Wildcards          : 5
//Nr of Aspect References  : 0