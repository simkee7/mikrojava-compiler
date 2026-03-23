// generated with ast extension for cup
// version 0.8
// 10/2/2026 23:45:19


package rs.ac.bg.etf.pp1.ast;

public class Statement_for extends Statement {

    private ForNonterm ForNonterm;
    private DesignatorStatementOpt DesignatorStatementOpt;
    private ForCondBegin ForCondBegin;
    private ConditionOpt ConditionOpt;
    private ForStepBegin ForStepBegin;
    private DesignatorStatementOpt DesignatorStatementOpt1;
    private ForBodyBegin ForBodyBegin;
    private Statement Statement;

    public Statement_for (ForNonterm ForNonterm, DesignatorStatementOpt DesignatorStatementOpt, ForCondBegin ForCondBegin, ConditionOpt ConditionOpt, ForStepBegin ForStepBegin, DesignatorStatementOpt DesignatorStatementOpt1, ForBodyBegin ForBodyBegin, Statement Statement) {
        this.ForNonterm=ForNonterm;
        if(ForNonterm!=null) ForNonterm.setParent(this);
        this.DesignatorStatementOpt=DesignatorStatementOpt;
        if(DesignatorStatementOpt!=null) DesignatorStatementOpt.setParent(this);
        this.ForCondBegin=ForCondBegin;
        if(ForCondBegin!=null) ForCondBegin.setParent(this);
        this.ConditionOpt=ConditionOpt;
        if(ConditionOpt!=null) ConditionOpt.setParent(this);
        this.ForStepBegin=ForStepBegin;
        if(ForStepBegin!=null) ForStepBegin.setParent(this);
        this.DesignatorStatementOpt1=DesignatorStatementOpt1;
        if(DesignatorStatementOpt1!=null) DesignatorStatementOpt1.setParent(this);
        this.ForBodyBegin=ForBodyBegin;
        if(ForBodyBegin!=null) ForBodyBegin.setParent(this);
        this.Statement=Statement;
        if(Statement!=null) Statement.setParent(this);
    }

    public ForNonterm getForNonterm() {
        return ForNonterm;
    }

    public void setForNonterm(ForNonterm ForNonterm) {
        this.ForNonterm=ForNonterm;
    }

    public DesignatorStatementOpt getDesignatorStatementOpt() {
        return DesignatorStatementOpt;
    }

    public void setDesignatorStatementOpt(DesignatorStatementOpt DesignatorStatementOpt) {
        this.DesignatorStatementOpt=DesignatorStatementOpt;
    }

    public ForCondBegin getForCondBegin() {
        return ForCondBegin;
    }

    public void setForCondBegin(ForCondBegin ForCondBegin) {
        this.ForCondBegin=ForCondBegin;
    }

    public ConditionOpt getConditionOpt() {
        return ConditionOpt;
    }

    public void setConditionOpt(ConditionOpt ConditionOpt) {
        this.ConditionOpt=ConditionOpt;
    }

    public ForStepBegin getForStepBegin() {
        return ForStepBegin;
    }

    public void setForStepBegin(ForStepBegin ForStepBegin) {
        this.ForStepBegin=ForStepBegin;
    }

    public DesignatorStatementOpt getDesignatorStatementOpt1() {
        return DesignatorStatementOpt1;
    }

    public void setDesignatorStatementOpt1(DesignatorStatementOpt DesignatorStatementOpt1) {
        this.DesignatorStatementOpt1=DesignatorStatementOpt1;
    }

    public ForBodyBegin getForBodyBegin() {
        return ForBodyBegin;
    }

    public void setForBodyBegin(ForBodyBegin ForBodyBegin) {
        this.ForBodyBegin=ForBodyBegin;
    }

    public Statement getStatement() {
        return Statement;
    }

    public void setStatement(Statement Statement) {
        this.Statement=Statement;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(ForNonterm!=null) ForNonterm.accept(visitor);
        if(DesignatorStatementOpt!=null) DesignatorStatementOpt.accept(visitor);
        if(ForCondBegin!=null) ForCondBegin.accept(visitor);
        if(ConditionOpt!=null) ConditionOpt.accept(visitor);
        if(ForStepBegin!=null) ForStepBegin.accept(visitor);
        if(DesignatorStatementOpt1!=null) DesignatorStatementOpt1.accept(visitor);
        if(ForBodyBegin!=null) ForBodyBegin.accept(visitor);
        if(Statement!=null) Statement.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(ForNonterm!=null) ForNonterm.traverseTopDown(visitor);
        if(DesignatorStatementOpt!=null) DesignatorStatementOpt.traverseTopDown(visitor);
        if(ForCondBegin!=null) ForCondBegin.traverseTopDown(visitor);
        if(ConditionOpt!=null) ConditionOpt.traverseTopDown(visitor);
        if(ForStepBegin!=null) ForStepBegin.traverseTopDown(visitor);
        if(DesignatorStatementOpt1!=null) DesignatorStatementOpt1.traverseTopDown(visitor);
        if(ForBodyBegin!=null) ForBodyBegin.traverseTopDown(visitor);
        if(Statement!=null) Statement.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(ForNonterm!=null) ForNonterm.traverseBottomUp(visitor);
        if(DesignatorStatementOpt!=null) DesignatorStatementOpt.traverseBottomUp(visitor);
        if(ForCondBegin!=null) ForCondBegin.traverseBottomUp(visitor);
        if(ConditionOpt!=null) ConditionOpt.traverseBottomUp(visitor);
        if(ForStepBegin!=null) ForStepBegin.traverseBottomUp(visitor);
        if(DesignatorStatementOpt1!=null) DesignatorStatementOpt1.traverseBottomUp(visitor);
        if(ForBodyBegin!=null) ForBodyBegin.traverseBottomUp(visitor);
        if(Statement!=null) Statement.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("Statement_for(\n");

        if(ForNonterm!=null)
            buffer.append(ForNonterm.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(DesignatorStatementOpt!=null)
            buffer.append(DesignatorStatementOpt.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(ForCondBegin!=null)
            buffer.append(ForCondBegin.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(ConditionOpt!=null)
            buffer.append(ConditionOpt.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(ForStepBegin!=null)
            buffer.append(ForStepBegin.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(DesignatorStatementOpt1!=null)
            buffer.append(DesignatorStatementOpt1.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(ForBodyBegin!=null)
            buffer.append(ForBodyBegin.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(Statement!=null)
            buffer.append(Statement.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [Statement_for]");
        return buffer.toString();
    }
}
