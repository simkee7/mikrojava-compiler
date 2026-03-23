// generated with ast extension for cup
// version 0.8
// 10/2/2026 23:45:19


package rs.ac.bg.etf.pp1.ast;

public class MethodDecList_e extends MethodDecList {

    public MethodDecList_e () {
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("MethodDecList_e(\n");

        buffer.append(tab);
        buffer.append(") [MethodDecList_e]");
        return buffer.toString();
    }
}
