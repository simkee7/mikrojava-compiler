// generated with ast extension for cup
// version 0.8
// 10/2/2026 23:45:19


package rs.ac.bg.etf.pp1.ast;

public class StatementList_more extends StatementList {

    private StatementList StatementList;
    private ZaGoTo ZaGoTo;

    public StatementList_more (StatementList StatementList, ZaGoTo ZaGoTo) {
        this.StatementList=StatementList;
        if(StatementList!=null) StatementList.setParent(this);
        this.ZaGoTo=ZaGoTo;
        if(ZaGoTo!=null) ZaGoTo.setParent(this);
    }

    public StatementList getStatementList() {
        return StatementList;
    }

    public void setStatementList(StatementList StatementList) {
        this.StatementList=StatementList;
    }

    public ZaGoTo getZaGoTo() {
        return ZaGoTo;
    }

    public void setZaGoTo(ZaGoTo ZaGoTo) {
        this.ZaGoTo=ZaGoTo;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(StatementList!=null) StatementList.accept(visitor);
        if(ZaGoTo!=null) ZaGoTo.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(StatementList!=null) StatementList.traverseTopDown(visitor);
        if(ZaGoTo!=null) ZaGoTo.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(StatementList!=null) StatementList.traverseBottomUp(visitor);
        if(ZaGoTo!=null) ZaGoTo.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("StatementList_more(\n");

        if(StatementList!=null)
            buffer.append(StatementList.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(ZaGoTo!=null)
            buffer.append(ZaGoTo.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [StatementList_more]");
        return buffer.toString();
    }
}
