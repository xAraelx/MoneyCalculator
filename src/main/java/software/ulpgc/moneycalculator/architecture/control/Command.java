package software.ulpgc.moneycalculator.architecture.control;

import software.ulpgc.moneycalculator.architecture.exceptions.ExceptAPICallException;

public interface Command {
    void execute() throws ExceptAPICallException;
}
