package io.github.kartoffell;

import java.io.PrintStream;
import java.io.PrintWriter;

public class UnwindException extends RuntimeException{
    private final Object o;

    public UnwindException(Object o) {
        this.o = o;
    }

    public Object getO() {
        return o;
    }

    @Override
    public synchronized Throwable fillInStackTrace() {
        return null;
    }

    @Override
    public StackTraceElement[] getStackTrace() {
        return null;
    }

    @Override
    protected Object clone() throws CloneNotSupportedException {
        return null;
    }

    @Override
    public void setStackTrace(StackTraceElement[] stackTrace) {

    }

    @Override
    public void printStackTrace(PrintWriter s) {

    }

    @Override
    public void printStackTrace(PrintStream s) {

    }

    @Override
    public void printStackTrace() {

    }

    @Override
    public synchronized Throwable initCause(Throwable cause) {
        return null;
    }

    @Override
    public synchronized Throwable getCause() {
        return null;
    }

    @Override
    public String getMessage() {
        return null;
    }

    @Override
    public String getLocalizedMessage() {
        return null;
    }

}
