package rs.ac.bg.etf.pp1;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Stack;

import rs.ac.bg.etf.pp1.ast.*;
import rs.etf.pp1.mj.runtime.Code;
import rs.etf.pp1.symboltable.Tab;
import rs.etf.pp1.symboltable.concepts.Obj;
import rs.etf.pp1.symboltable.concepts.Struct;

public class CodeGenerator extends VisitorAdaptor {

	private int mainPc;

	public int getMainPc() {
		return this.mainPc;
	}

	private void initializePredeclaredMethods() {
		// 'ord' and 'chr' are the same code.
		Obj ordMethod = Tab.find("ord");
		Obj chrMethod = Tab.find("chr");
		ordMethod.setAdr(Code.pc);
		chrMethod.setAdr(Code.pc);
		Code.put(Code.enter);
		Code.put(1);
		Code.put(1);
		Code.put(Code.load_n);
		Code.put(Code.exit);
		Code.put(Code.return_);

		Obj lenMethod = Tab.find("len");
		lenMethod.setAdr(Code.pc);
		Code.put(Code.enter);
		Code.put(1);
		Code.put(1);
		Code.put(Code.load_n);
		Code.put(Code.arraylength);
		Code.put(Code.exit);
		Code.put(Code.return_);

	}

	CodeGenerator() {
		this.initializePredeclaredMethods();
	}

	/* METHOD DECLARATIONS */
	@Override
	public void visit(MethodName_void methodName_void) {
		methodName_void.obj.setAdr(Code.pc);
		if (methodName_void.getI1().equalsIgnoreCase("main"))
			this.mainPc = Code.pc;

		Code.put(Code.enter);
		Code.put(methodName_void.obj.getLevel());// b1
		Code.put(methodName_void.obj.getLocalSymbols().size());// b2
	}

	@Override
	public void visit(MethodName_type methodName_type) {
		methodName_type.obj.setAdr(Code.pc);
		Code.put(Code.enter);
		Code.put(methodName_type.obj.getLevel());// b1
		Code.put(methodName_type.obj.getLocalSymbols().size());// b2
	}

	@Override
	public void visit(MethodDecl methodDecl) {
		Code.put(Code.exit);
		Code.put(Code.return_);
	}

	/* STATEMENTS */

	// designator statements
	@Override
	public void visit(DesignatorStatement_assign designatorStatement_assign) {
		Code.store(designatorStatement_assign.getDesignator().obj);
	}

	@Override
	public void visit(DesignatorStatement_actpars designatorStatement_actpars) {
		int offset = designatorStatement_actpars.getDesignator().obj.getAdr() - Code.pc;
		Code.put(Code.call);
		Code.put2(offset);

		if (designatorStatement_actpars.getDesignator().obj.getType() != Tab.noType)
			Code.put(Code.pop);// ako nije void metoda=>skidaj sa steka
	}

	@Override
	public void visit(DesignatorStatement_inc designatorStatement_inc) {
		if (designatorStatement_inc.getDesignator().obj.getKind() == Obj.Elem)
			Code.put(Code.dup2);
		Code.load(designatorStatement_inc.getDesignator().obj);
		Code.loadConst(1);
		Code.put(Code.add);
		Code.store(designatorStatement_inc.getDesignator().obj);
	}

	@Override
	public void visit(DesignatorStatement_dec designatorStatement_dec) {
		if (designatorStatement_dec.getDesignator().obj.getKind() == Obj.Elem)
			Code.put(Code.dup2);
		Code.load(designatorStatement_dec.getDesignator().obj);
		Code.loadConst(1);
		Code.put(Code.sub);
		Code.store(designatorStatement_dec.getDesignator().obj);
	}

	// single statements
	@Override
	public void visit(Statement_print1 statement_print1) {
		Code.loadConst(0);
		if (statement_print1.getExpr().struct.equals(Tab.charType))
			Code.put(Code.bprint);
		else
			Code.put(Code.print);
	}

	@Override
	public void visit(Statement_print2 statement_print2) {
		Code.loadConst(statement_print2.getN2());
		if (statement_print2.getExpr().struct.equals(Tab.charType))
			Code.put(Code.bprint);
		else
			Code.put(Code.print);
	}

	@Override
	public void visit(Statement_return1 statement_return1) {
		Code.put(Code.exit);
		Code.put(Code.return_);
	}

	@Override
	public void visit(Statement_return2 statement_return2) {
		Code.put(Code.exit);
		Code.put(Code.return_);
	}

	@Override
	public void visit(Statement_read statement_read) {
		if (statement_read.getDesignator().obj.getType().equals(Tab.charType))
			Code.put(Code.bread);
		else
			Code.put(Code.read);
		Code.store(statement_read.getDesignator().obj);
	}

	/* EXPR */
	@Override
	public void visit(AddExpr_terms addExpr_terms) {
		if (addExpr_terms.getAddop() instanceof Addop_plus)
			Code.put(Code.add);
		else if (addExpr_terms.getAddop() instanceof Addop_minus)
			Code.put(Code.sub);
	}

	@Override
	public void visit(MulopFactorList_mul mulopFactorList_mul) {
		if (mulopFactorList_mul.getMulop() instanceof Mulop_mul)
			Code.put(Code.mul);
		else if (mulopFactorList_mul.getMulop() instanceof Mulop_div)
			Code.put(Code.div);
		else if (mulopFactorList_mul.getMulop() instanceof Mulop_mod)
			Code.put(Code.rem);
	}

	@Override
	public void visit(Factor factor) {
		if (factor.getUnary() instanceof Unary_m)
			Code.put(Code.neg);
	}// dobar primer pogledaj cup (a=-5;)

	// Factor
	@Override
	public void visit(FactorSub_n factorSub_n) {
		Code.loadConst(factorSub_n.getN1());
	}

	@Override
	public void visit(FactorSub_c factorSub_c) {
		Code.loadConst(factorSub_c.getC1());
	}

	@Override
	public void visit(FactorSub_b factorSub_b) {
		Code.loadConst(factorSub_b.getB1());
	}

	@Override
	public void visit(FactorSub_var factorSub_var) {
		if (!(factorSub_var.getDesignator() instanceof Designator_length))
			Code.load(factorSub_var.getDesignator().obj);
	}

	@Override
	public void visit(FactorSub_new_array factorSub_new_array) {
		Code.put(Code.newarray);
		if (factorSub_new_array.getType().struct.equals(Tab.charType))
			Code.put(0);
		else
			Code.put(1);
	}

	@Override
	public void visit(FactorSub_meth factorSub_meth) {
		int offset = factorSub_meth.getDesignator().obj.getAdr() - Code.pc;
		Code.put(Code.call);
		Code.put2(offset);
	}

	// designator
	@Override
	public void visit(DesignatorArrayName designatorArrayName) {
		Code.load(designatorArrayName.obj);
	}

	@Override
	public void visit(Designator_length designator_length) {
		Code.load(designator_length.getDesignatorDot().obj);
		Code.put(Code.arraylength);
	}

	// Condition
	private Stack<Integer> skipCondFact = new Stack<>();
	private Stack<Integer> skipCondition = new Stack<>();
	private Stack<Integer> skipThen = new Stack<>();
	private Stack<Integer> skipElse = new Stack<>();

	private int returnRelop(Relop relop) {
		if (relop instanceof Relop_eq)
			return Code.eq;
		else if (relop instanceof Relop_ge)
			return Code.ge;
		else if (relop instanceof Relop_ne)
			return Code.ne;
		else if (relop instanceof Relop_lt)
			return Code.lt;
		else if (relop instanceof Relop_le)
			return Code.le;
		else
			return Code.gt;
	}

	@Override
	public void visit(CondFact_expr condFact_expr) {// posto moze biti samo(true/false)
		Code.loadConst(0);// ovu nulu uporedjujemo sa tim expr (ne)=>skaci ukoliko su jednake, a izadji
							// ako nisu (skaci ako je false)
		Code.putFalseJump(Code.ne, 0);// netacna
		skipCondFact.push(Code.pc - 2);
		// tacna
	}// 1

	@Override
	public void visit(CondFact_rel condFact_rel) {
		Code.putFalseJump(returnRelop(condFact_rel.getRelop()), 0);// netacna
		skipCondFact.push(Code.pc - 2);
		// tacna
	}// 1

	@Override
	public void visit(CondTerm condTerm) {
		// tacne
		Code.putJump(0);// te tacne idu na then granu
		skipCondition.push(Code.pc - 2);
		// vracanje netacnih
		while (!skipCondFact.empty())
			Code.fixup(skipCondFact.pop());
		// netacne
	}// 2

	@Override
	public void visit(Condition condition) {
		if (condition.getParent() instanceof ConditionOpt_yes) {
			Code.putJump(0);
			forFalseJumpStack.pop();
			forFalseJumpStack.push(Code.pc - 2);
			while (!skipCondition.empty()) {
				forTrueJumpStack.peek().add(skipCondition.pop());
			}
		} else if (condition.getParent() instanceof Expr_condition) {
			Code.putJump(0);
			ternaryFalseJump.push(Code.pc - 2);
			while (!skipCondition.empty())
				Code.fixup(skipCondition.pop());
		} else if (condition.getParent() instanceof Statement_do) {
			Code.putJump(0); // false grana izlazi iz petlje
			int exitAdr = Code.pc - 2;

			while (!skipCondition.empty())
				Code.fixup(skipCondition.pop()); // true grane idu na povratak u telo

			Code.putJump(doStartStack.peek()); // vrati se na pocetak do tela
			Code.fixup(exitAdr); // izlaz iz petlje
		} else {
			// netacni
			Code.putJump(0);// netacni idu na else granu
			skipThen.push(Code.pc - 2);
			// then
			while (!skipCondition.empty())
				Code.fixup(skipCondition.pop());
			// tacne
		}
	}// 3

	@Override
	public void visit(ElseStmt_no elseStmt_no) {// ako if nema else granu
		// tacne
		Code.fixup(skipThen.pop());
		// tacne + netacne
	}// 4

	@Override
	public void visit(Else else_) {
		// tacne
		Code.putJump(0);// tacne idu na kraj else, jer tacne ne rade else
		skipElse.push(Code.pc - 2);
		Code.fixup(skipThen.pop());
		// netacne
	}// 4

	@Override
	public void visit(ElseStmt_yes elseStmt_yes) {
		// netacne
		Code.fixup(skipElse.pop());// vracamo tacne koji su preskocili else
		// netacne + tacne
	}// 5

	// For petlja
	private Stack<Integer> forCondPcStack = new Stack<>(); // adresa pocetka provere uslova
	private Stack<Integer> forStepPcStack = new Stack<>(); // adresa pocetka step dela
	private Stack<Integer> forFalseJumpStack = new Stack<>(); // false skok iz uslova ka kraju petlje (-1 ako nema
																// uslova)
	private Stack<List<Integer>> forTrueJumpStack = new Stack<>(); // true skokovi iz uslova ka telu
	private Stack<List<Integer>> breakJumpStack = new Stack<>();

	@Override
	public void visit(ForNonterm forNonterm) {
		forFalseJumpStack.push(-1);
		forTrueJumpStack.push(new ArrayList<Integer>());
		breakJumpStack.push(new ArrayList<Integer>());
		breakContextStack.push(1);
	}

	@Override
	public void visit(ForCondBegin forCondBegin) {
		forCondPcStack.push(Code.pc);// mesto gde nam pocinje Condition za for
	}

	@Override
	public void visit(ConditionOpt_no conditionOpt_no) {
		if (conditionOpt_no.getParent() instanceof Statement_for) {
			Code.putJump(0);
			forTrueJumpStack.peek().add(Code.pc - 2);
		}
	}

	@Override
	public void visit(ForStepBegin forStepBegin) {
		forStepPcStack.push(Code.pc);// mesto gde nam pocinje designator
	}

	@Override
	public void visit(ForBodyBegin forBodyBegin) {// pre statementa
		Code.putJump(forCondPcStack.peek());
		for (int adr : forTrueJumpStack.peek())
			Code.fixup(adr);
		forTrueJumpStack.peek().clear();
	}

	@Override
	public void visit(Statement_for statement_for) {
		Code.putJump(forStepPcStack.peek());
		int falseAdr = forFalseJumpStack.pop();
		if (falseAdr != -1)
			Code.fixup(falseAdr);

		for (int adr : breakJumpStack.pop())
			Code.fixup(adr);

		forCondPcStack.pop();
		forStepPcStack.pop();
		forTrueJumpStack.pop();
		breakContextStack.pop();
	}

	@Override
	public void visit(Statement_break statement_break) {
		Code.putJump(0);
		int adr = Code.pc - 2;
		if (breakContextStack.peek() == 2)
			switchBreakFixupStack.peek().add(adr);
		else
			breakJumpStack.peek().add(adr);
	}

	@Override
	public void visit(Statement_continue statement_continue) {
		// Code.putJump(forStepPcStack.peek());
		SyntaxNode p = statement_continue.getParent();
		while (p != null && !(p instanceof Statement_for) && !(p instanceof Statement_do))
			p = p.getParent();

		if (p instanceof Statement_for)
			Code.putJump(forStepPcStack.peek());
		else {
			Code.putJump(0);
			doContinueFixups.peek().add(Code.pc - 2);
		}
	}

	@Override
	public void visit(Statement_do statement_do) {
		while (!breakJumpStack.peek().isEmpty())
			Code.fixup(breakJumpStack.peek().remove(0));

		breakJumpStack.pop();
		breakContextStack.pop();
		doStartStack.pop();
		doCondStack.pop();
		doContinueFixups.pop();
	}

	// do while
	private Stack<Integer> doStartStack = new Stack<>();
	private Stack<Integer> doCondStack = new Stack<>();
	private Stack<List<Integer>> doContinueFixups = new Stack<>();

	@Override
	public void visit(DoNonterm doNonterm) {
		doStartStack.push(Code.pc);
		doContinueFixups.push(new ArrayList<Integer>());
		breakJumpStack.push(new ArrayList<Integer>());
		breakContextStack.push(1);
	}

	@Override
	public void visit(WhileNonterm whileNonterm) {
		doCondStack.push(Code.pc);
		while (!doContinueFixups.peek().isEmpty())
			Code.fixup(doContinueFixups.peek().remove(0));
	}

	// condition?expr:expr
	private Stack<Integer> ternaryFalseJump = new Stack<>();
	private Stack<Integer> ternaryEndJump = new Stack<>();

	@Override
	public void visit(TernaryElse ternaryElse) {
		Code.putJump(0);
		ternaryEndJump.push(Code.pc - 2);
		Code.fixup(ternaryFalseJump.pop());
	}

	@Override
	public void visit(Expr_condition expr_condition) {
		Code.fixup(ternaryEndJump.pop());
	}

	// switch
	private Stack<List<Integer>> switchCaseValuesStack = new Stack<>();
	private Stack<List<Integer>> switchCaseBodyPcStack = new Stack<>();
	private Stack<Integer> switchCompareEntryFixupStack = new Stack<>();
	private Stack<List<Integer>> switchBreakFixupStack = new Stack<>();
	private Stack<Integer> switchExitFixupStack = new Stack<>();
	private Stack<Integer> breakContextStack = new Stack<>();

	@Override
	public void visit(SwitchNonterm switchNonterm) {
		switchCaseValuesStack.push(new ArrayList<Integer>());
		switchCaseBodyPcStack.push(new ArrayList<Integer>());
		switchBreakFixupStack.push(new ArrayList<Integer>());
		breakContextStack.push(2);
	}

	@Override
	public void visit(SwitchExprBegin switchExprBegin) {
		Code.putJump(0);
		switchCompareEntryFixupStack.push(Code.pc - 2);
	}

	@Override
	public void visit(CaseBegin caseBegin) {
		CaseItem caseItem = (CaseItem) caseBegin.getParent();
		switchCaseValuesStack.peek().add(caseItem.getN1());
		switchCaseBodyPcStack.peek().add(Code.pc);
	}

	@Override
	public void visit(Statement_switch statement_switch) {
		Code.putJump(0);
		switchExitFixupStack.push(Code.pc - 2);
		Code.fixup(switchCompareEntryFixupStack.pop());

		List<Integer> caseValues = switchCaseValuesStack.pop();
		List<Integer> caseBodyPcs = switchCaseBodyPcStack.pop();
		List<Integer> breakFixups = switchBreakFixupStack.pop();

		for (int i = 0; i < caseValues.size(); i++) {
			Code.put(Code.dup);
			Code.loadConst(caseValues.get(i));
			Code.putFalseJump(Code.eq, 0);
			int nextCompareFixup = Code.pc - 2;

			Code.put(Code.pop);
			Code.putJump(caseBodyPcs.get(i));
			Code.fixup(nextCompareFixup);
		}
		Code.put(Code.pop);
		Code.fixup(switchExitFixupStack.pop());

		for (int adr : breakFixups)
			Code.fixup(adr);

		breakContextStack.pop();
	}

	// goto + label
	private HashMap<String, Integer> labels = new HashMap<>();
	private HashMap<String, List<Integer>> patchAddrs = new HashMap<>();

	@Override
	public void visit(Label label) {
		labels.put(label.getI1(), Code.pc);

		if (patchAddrs.containsKey(label.getI1()))
			while (!patchAddrs.get(label.getI1()).isEmpty())
				Code.fixup(patchAddrs.get(label.getI1()).remove(0));
	}

	@Override
	public void visit(Statement_goto statement_goto) {
		if (labels.containsKey(statement_goto.getI1()))
			Code.putJump(labels.get(statement_goto.getI1()));
		else {
			Code.putJump(0);
			int patchAddr = Code.pc - 2;
			List<Integer> l;
			if (patchAddrs.containsKey(statement_goto.getI1()))
				l = patchAddrs.get(statement_goto.getI1());
			else {
				l = new ArrayList<>();
				patchAddrs.put(statement_goto.getI1(), l);
			}
			l.add(patchAddr);
		}
	}

}
