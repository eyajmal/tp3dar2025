package act3_2;

import java.io.Serializable;

public class Operation implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private double operand1;
    private double operand2;
    private char operator;
    private double result;
    private int operationId;
    
    public Operation(double op1, double op2, char op) {
        this.operand1 = op1;
        this.operand2 = op2;
        this.operator = op;
    }
    
    // Getters et Setters
    public double getOperand1() { return operand1; }
    public double getOperand2() { return operand2; }
    public char getOperator() { return operator; }
    public double getResult() { return result; }
    public void setResult(double result) { this.result = result; }
    public int getOperationId() { return operationId; }
    public void setOperationId(int id) { this.operationId = id; }
    
    @Override
    public String toString() {
        return operand1 + " " + operator + " " + operand2 + " = " + result + " (ID: " + operationId + ")";
    }
}