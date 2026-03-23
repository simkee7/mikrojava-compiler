// generated with ast extension for cup
// version 0.8
// 10/2/2026 23:45:19


package rs.ac.bg.etf.pp1.ast;

public class VarDecListMore_more extends VarDecListMore {

    private VarDecListMore VarDecListMore;
    private VarDecList VarDecList;

    public VarDecListMore_more (VarDecListMore VarDecListMore, VarDecList VarDecList) {
        this.VarDecListMore=VarDecListMore;
        if(VarDecListMore!=null) VarDecListMore.setParent(this);
        this.VarDecList=VarDecList;
        if(VarDecList!=null) VarDecList.setParent(this);
    }

    public VarDecListMore getVarDecListMore() {
        return VarDecListMore;
    }

    public void setVarDecListMore(VarDecListMore VarDecListMore) {
        this.VarDecListMore=VarDecListMore;
    }

    public VarDecList getVarDecList() {
        return VarDecList;
    }

    public void setVarDecList(VarDecList VarDecList) {
        this.VarDecList=VarDecList;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(VarDecListMore!=null) VarDecListMore.accept(visitor);
        if(VarDecList!=null) VarDecList.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(VarDecListMore!=null) VarDecListMore.traverseTopDown(visitor);
        if(VarDecList!=null) VarDecList.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(VarDecListMore!=null) VarDecListMore.traverseBottomUp(visitor);
        if(VarDecList!=null) VarDecList.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("VarDecListMore_more(\n");

        if(VarDecListMore!=null)
            buffer.append(VarDecListMore.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(VarDecList!=null)
            buffer.append(VarDecList.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [VarDecListMore_more]");
        return buffer.toString();
    }
}
