// generated with ast extension for cup
// version 0.8
// 10/2/2026 23:45:19


package rs.ac.bg.etf.pp1.ast;

public class CaseItem implements SyntaxNode {

    private SyntaxNode parent;
    private int line;
    private Integer N1;
    private CaseBegin CaseBegin;
    private StatementList StatementList;

    public CaseItem (Integer N1, CaseBegin CaseBegin, StatementList StatementList) {
        this.N1=N1;
        this.CaseBegin=CaseBegin;
        if(CaseBegin!=null) CaseBegin.setParent(this);
        this.StatementList=StatementList;
        if(StatementList!=null) StatementList.setParent(this);
    }

    public Integer getN1() {
        return N1;
    }

    public void setN1(Integer N1) {
        this.N1=N1;
    }

    public CaseBegin getCaseBegin() {
        return CaseBegin;
    }

    public void setCaseBegin(CaseBegin CaseBegin) {
        this.CaseBegin=CaseBegin;
    }

    public StatementList getStatementList() {
        return StatementList;
    }

    public void setStatementList(StatementList StatementList) {
        this.StatementList=StatementList;
    }

    public SyntaxNode getParent() {
        return parent;
    }

    public void setParent(SyntaxNode parent) {
        this.parent=parent;
    }

    public int getLine() {
        return line;
    }

    public void setLine(int line) {
        this.line=line;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(CaseBegin!=null) CaseBegin.accept(visitor);
        if(StatementList!=null) StatementList.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(CaseBegin!=null) CaseBegin.traverseTopDown(visitor);
        if(StatementList!=null) StatementList.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(CaseBegin!=null) CaseBegin.traverseBottomUp(visitor);
        if(StatementList!=null) StatementList.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("CaseItem(\n");

        buffer.append(" "+tab+N1);
        buffer.append("\n");

        if(CaseBegin!=null)
            buffer.append(CaseBegin.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(StatementList!=null)
            buffer.append(StatementList.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [CaseItem]");
        return buffer.toString();
    }
}
