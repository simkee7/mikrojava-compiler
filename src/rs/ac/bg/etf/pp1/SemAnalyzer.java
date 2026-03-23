package rs.ac.bg.etf.pp1;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.apache.log4j.Logger;

import rs.ac.bg.etf.pp1.ast.*;
import rs.etf.pp1.symboltable.Tab;
import rs.etf.pp1.symboltable.concepts.Obj;
import rs.etf.pp1.symboltable.concepts.Struct;

public class SemAnalyzer extends VisitorAdaptor {

	private boolean errorDetected = false;
	Logger log = Logger.getLogger(getClass());
	private Obj currentProgam;
	private Struct currentType;
	private int constant;
	private Struct constantType;
	private Struct boolType = Tab.find("bool").getType();
	private Obj currentEnum = null;
	private int enumNextValue = 0;
	private Obj mainMethod;
	private Obj currentMethod;
	private boolean returnHappened;
	private int loopCnt = 0;
	private int switchCnt = 0;
	private Set<Integer> caseValues = null;
	int nVars;

	// log message
	public void report_error(String message, SyntaxNode info) {
		errorDetected = true;
		StringBuilder msg = new StringBuilder(message);
		int line = (info == null) ? 0 : info.getLine();
		if (line != 0)
			msg.append(" na liniji ").append(line);
		log.error(msg.toString());
	}

	public void report_info(String message, SyntaxNode info) {
		StringBuilder msg = new StringBuilder(message);
		int line = (info == null) ? 0 : info.getLine();
		if (line != 0)
			msg.append(" na liniji ").append(line);
		log.info(msg.toString());
	}

	private String structToString(Struct s) {
		if (s == null)
			return "null";
		switch (s.getKind()) {
		case Struct.Int:
			return "int";
		case Struct.Char:
			return "char";
		case Struct.Bool:
			return "bool";
		case Struct.Array:
			return "Arr of " + structToString(s.getElemType());
		case Struct.Class:
			return "Class";
		case Struct.Enum:
			return "enum";
		case Struct.None:
			return "noType";
		default:
			return "Struct(" + s.getKind() + ")";
		}
	}

	private String objToString(Obj o) {
		if (o == null)
			return "null";
		String kind;
		switch (o.getKind()) {
		case Obj.Con:
			kind = "Con";
			break;
		case Obj.Var:
			kind = "Var";
			break;
		case Obj.Type:
			kind = "Type";
			break;
		case Obj.Meth:
			kind = "Meth";
			break;
		case Obj.Fld:
			kind = "Fld";
			break;
		case Obj.Elem:
			kind = "Elem";
			break;
		case Obj.Prog:
			kind = "Prog";
			break;
		default:
			kind = "Obj(" + o.getKind() + ")";
		}
		return kind + " " + o.getName() + ": " + structToString(o.getType()) + ", " + o.getAdr() + ", " + o.getLevel();
	}

	private void report_search(String symName, Obj obj, SyntaxNode info) {
		report_info("Pretraga na " + info.getLine() + "(" + symName + "), nadjeno " + objToString(obj), info);
	}

	public boolean passed() {
		return !errorDetected;
	}

	/* SEM PASS CODE */

	@Override
	public void visit(ProgramName programName) {
		currentProgam = Tab.insert(Obj.Prog, programName.getI1(), Tab.noType);
		Tab.openScope();
	}

	@Override
	public void visit(Program program) {
		nVars = Tab.currentScope().getnVars();
		Tab.chainLocalSymbols(currentProgam);
		Tab.closeScope();
		currentProgam = null;

		if (mainMethod == null || mainMethod.getLevel() > 0)
			report_error("Program nema adekvatnu main metodu-(void i bez formalnih parametara)", program);
	}

	/* CONST DECL */
	@Override
	public void visit(ConDecl conDecl) {
		Obj conObj = Tab.find(conDecl.getI1());
		if (conObj != Tab.noObj)
			report_error("Dvostruka definicija konstante: " + conDecl.getI1(), conDecl);
		else {
			if (constantType.assignableTo(currentType)) {
				conObj = Tab.insert(Obj.Con, conDecl.getI1(), currentType);
				conObj.setAdr(constant);
			} else
				report_error("Neadekvatna dodela konstanti " + conDecl.getI1(), conDecl);
		}
	}

	@Override
	public void visit(Constant_number constant_number) {
		constant = constant_number.getN1();
		constantType = Tab.intType;
	}

	@Override
	public void visit(Constant_character constant_character) {
		constant = constant_character.getC1();
		constantType = Tab.charType;
	}

	@Override
	public void visit(Constant_bool constant_bool) {
		constant = constant_bool.getB1();
		constantType = boolType;
	}

	/* VAR DECL */
	@Override
	public void visit(VarDecl_var varDecl_var) {
		Obj varObj = null;
		if (currentMethod == null)
			varObj = Tab.find(varDecl_var.getI1());
		else
			varObj = Tab.currentScope().findSymbol(varDecl_var.getI1());
		if (varObj == null || varObj == Tab.noObj)
			varObj = Tab.insert(Obj.Var, varDecl_var.getI1(), currentType);
		else
			report_error("Dvostruka definicija promenljive: " + varDecl_var.getI1(), varDecl_var);
	}

	@Override
	public void visit(VarDecl_array varDecl_array) {
		Obj varObj = null;
		if (currentMethod == null)
			varObj = Tab.find(varDecl_array.getI1());
		else
			varObj = Tab.currentScope().findSymbol(varDecl_array.getI1());
		if (varObj == null || varObj == Tab.noObj)
			varObj = Tab.insert(Obj.Var, varDecl_array.getI1(), new Struct(Struct.Array, currentType));
		else
			report_error("Dvostruka definicija promenljive: " + varDecl_array.getI1(), varDecl_array);
	}

	/* ENUM DECL */
	@Override
	public void visit(EnumName enumName) {
		String name = enumName.getI1();
		if (Tab.find(name) != Tab.noObj)
			report_error("Dvostruka definicija enum-a: " + name, enumName);
		else {
			Struct enumStruct = new Struct(Struct.Enum);
			currentEnum = Tab.insert(Obj.Type, name, enumStruct);
			Tab.openScope(); // clanovi enum-a
			enumNextValue = 0;
		}
	}

	@Override
	public void visit(EnumDecList e) {
		Tab.chainLocalSymbols(currentEnum);
		Tab.closeScope();
		currentEnum = null;
	}

	private boolean enumValueExists(int value) { // dal postoji u enumu vec
		for (Obj o : Tab.currentScope().values()) {
			if (o.getKind() == Obj.Con && o.getAdr() == value)
				return true;
		}
		return false;
	}

	@Override
	public void visit(EnumDecl_simple enumDecl_simple) {
		String name = enumDecl_simple.getI1();
		int value = enumNextValue;

		if (Tab.currentScope().findSymbol(name) != null)
			report_error("Dvostruka definicija enum konstante: " + name, enumDecl_simple);
		else if (enumValueExists(value))
			report_error("Enum vrednost mora biti jedinstvena (vrednost " + value + " je već zauzeta)",
					enumDecl_simple);
		else {
			Obj c = Tab.insert(Obj.Con, name, Tab.intType);
			c.setAdr(value);
			enumNextValue = value + 1;
		}
	}

	@Override
	public void visit(EnumDecl_value enumDecl_value) {
		String name = enumDecl_value.getI1();
		int value = enumDecl_value.getN2();

		if (Tab.currentScope().findSymbol(name) != null)
			report_error("Dvostruka definicija enum konstante: " + name, enumDecl_value);
		else if (enumValueExists(value))
			report_error("Enum vrednost mora biti jedinstvena (vrednost " + value + " je već zauzeta)", enumDecl_value);
		else {
			Obj c = Tab.insert(Obj.Con, name, Tab.intType);
			c.setAdr(value);
			enumNextValue = value + 1;
		}
	}

	@Override
	public void visit(Type type) {
		Obj typeObj = Tab.find(type.getI1());
		if (typeObj == Tab.noObj) {
			report_error("Nepostojeci tip podatka: " + type.getI1(), type);
			type.struct = currentType = Tab.noType;
		} else if (typeObj.getKind() != Obj.Type) {
			report_error("Neadekvatan tip podatka: " + type.getI1(), type);
			type.struct = currentType = Tab.noType;
		} else
			type.struct = currentType = typeObj.getType();
	}

	/* METHOD DECL */
	@Override
	public void visit(MethodName_type methodName_type) {
		setOfLabels = new HashSet<>();
		setOfGoToLabels = new HashSet<>();
		methodName_type.obj = currentMethod = Tab.insert(Obj.Meth, methodName_type.getI2(), currentType);
		Tab.openScope();
	}

	@Override
	public void visit(MethodName_void methodName_void) {
		setOfLabels = new HashSet<>();
		setOfGoToLabels = new HashSet<>();
		methodName_void.obj = currentMethod = Tab.insert(Obj.Meth, methodName_void.getI1(), Tab.noType);
		Tab.openScope();
		if (methodName_void.getI1().equalsIgnoreCase("main"))
			mainMethod = currentMethod;
	}

	@Override
	public void visit(MethodDecl methodDecl) {
		Tab.chainLocalSymbols(currentMethod);
		Tab.closeScope();
		if (currentMethod.getType() != Tab.noType && !returnHappened)
			report_error("Ne postoji iskaz return unutar metode: " + currentMethod.getName(), methodDecl);

		if(!setOfLabels.containsAll(setOfGoToLabels))
			report_error("Postoji neadekvatan goto statement u metodi: " + currentMethod.getName(), methodDecl);
		setOfLabels = null;
		setOfGoToLabels = null;
		currentMethod = null;
		returnHappened = false;
	}

	/* FORM PARS DECL */
	@Override
	public void visit(FormPars_var formPars_var) {
		Obj varObj = null;
		if (currentMethod == null)
			report_error("Semanticka greska. [FormPars_var]", formPars_var);
		else
			varObj = Tab.currentScope().findSymbol(formPars_var.getI2());
		if (varObj == null || varObj == Tab.noObj) {
			varObj = Tab.insert(Obj.Var, formPars_var.getI2(), currentType);
			varObj.setFpPos(1);
			currentMethod.setLevel(currentMethod.getLevel() + 1);
		} else
			report_error("Dvostruka definicija formalnog parametra: " + formPars_var.getI2(), formPars_var);
	}

	@Override
	public void visit(FormPars_array formPars_array) {
		Obj varObj = null;
		if (currentMethod == null)
			report_error("Semanticka greska. [FormPars_array]", formPars_array);
		else
			varObj = Tab.currentScope().findSymbol(formPars_array.getI2());
		if (varObj == null || varObj == Tab.noObj) {
			varObj = Tab.insert(Obj.Var, formPars_array.getI2(), new Struct(Struct.Array, currentType));
			varObj.setFpPos(1);
			currentMethod.setLevel(currentMethod.getLevel() + 1);
		} else
			report_error("Dvostruka definicija promenljive: " + formPars_array.getI2(), formPars_array);
	}

	/* KONTEKSTNI USLOVI */

	// Designator
	@Override
	public void visit(Designator_var designator_var) {
		Obj varObj = Tab.find(designator_var.getI1());
		if (varObj == Tab.noObj) {
			report_error("Pristup nedefinisanoj promenljivoj: " + designator_var.getI1(), designator_var);
			designator_var.obj = Tab.noObj;
		} else if (varObj.getKind() != Obj.Var && varObj.getKind() != Obj.Con && varObj.getKind() != Obj.Meth) {
			report_error("Neadekvatna promenljiva: " + designator_var.getI1(), designator_var);
			designator_var.obj = Tab.noObj;
		} else {
			designator_var.obj = varObj;
			if (varObj.getKind() == Obj.Con || varObj.getKind() == Obj.Var) {
				report_search(designator_var.getI1(), varObj, designator_var);
			}
		}
	}

	@Override
	public void visit(DesignatorArrayName designatorArrayName) {
		Obj arrObj = Tab.find(designatorArrayName.getI1());
		if (arrObj == Tab.noObj) {
			report_error("Pristup nedefinisanoj promenljivoj niza: " + designatorArrayName.getI1(),
					designatorArrayName);
			designatorArrayName.obj = Tab.noObj;
		} else if (arrObj.getKind() != Obj.Var || arrObj.getType().getKind() != Struct.Array) {
			report_error("Neadekvatna promenljiva niza: " + designatorArrayName.getI1(), designatorArrayName);
			designatorArrayName.obj = Tab.noObj;
		} else
			designatorArrayName.obj = arrObj;
	}

	@Override
	public void visit(Designator_elem designator_elem) {
		Obj arrObj = designator_elem.getDesignatorArrayName().obj;
		if (arrObj == Tab.noObj)
			designator_elem.obj = Tab.noObj;
		else if (!designator_elem.getExpr().struct.equals(Tab.intType)) {
			report_error("Indeksiranje sa ne int vrednoscu! [Designator_elem]", designator_elem);
			designator_elem.obj = Tab.noObj;
		} else {
			designator_elem.obj = new Obj(Obj.Elem, arrObj.getName() + "[$]", arrObj.getType().getElemType());
			report_search(arrObj.getName(), designator_elem.obj, designator_elem);
		}
	}

	@Override
	public void visit(Designator_enum designator_enum) {
		String enumName = designator_enum.getDesignatorDot().getI1();
		String memberName = designator_enum.getI2();
		Obj enumObj = Tab.find(enumName);
		if (enumObj == Tab.noObj || enumObj.getKind() != Obj.Type) {
			report_error("Levi deo mora biti tip enum: " + enumName, designator_enum);
			designator_enum.obj = Tab.noObj;
			return;
		} else if (enumObj.getType().getKind() != Struct.Enum) {
			report_error(enumName + " nije enum tip!", designator_enum);
			designator_enum.obj = Tab.noObj;
			return;
		}

		Obj memberObj = null;
		for (Obj o : enumObj.getLocalSymbols()) {
			if (o.getName().equals(memberName)) {
				memberObj = o;
				break;
			}
		}
		if (memberObj == null || memberObj.getKind() != Obj.Con) {
			report_error("Nepoznata enum konstanta: " + enumName + "." + memberName, designator_enum);
			designator_enum.obj = Tab.noObj;
		} else {
			designator_enum.obj = memberObj;
			report_search(enumName + "." + memberName, memberObj, designator_enum);
		}
	}

	@Override
	public void visit(Designator_length designator_length) {
		Obj arrObj = designator_length.getDesignatorDot().obj;
		if (arrObj == Tab.noObj) {
			report_error("Nepoznati identifikator: " + designator_length.getDesignatorDot().getI1(), designator_length);
			designator_length.obj = Tab.noObj;
		} else if (arrObj.getType().getKind() != Struct.Array) {
			report_error("Ovaj objekat nije niz: " + designator_length.getDesignatorDot().getI1(), designator_length);
			designator_length.obj = Tab.noObj;
		} else
			designator_length.obj = new Obj(Obj.Con, designator_length.getDesignatorDot().getI1() + ".length",
					Tab.intType);
	}

	@Override
	public void visit(DesignatorDot designatorDot) {
		String name = designatorDot.getI1();
		Obj o = Tab.find(name);
		if (o == Tab.noObj) {
			report_error("Nepoznati identifikator: " + name, designatorDot);
			designatorDot.obj = Tab.noObj;
		} else {
			designatorDot.obj = o;
		}
	}

	// FactorSub
	@Override
	public void visit(FactorSub_n factorSub_n) {
		factorSub_n.struct = Tab.intType;
	}

	@Override
	public void visit(FactorSub_b factorSub_b) {
		factorSub_b.struct = boolType;
	}

	@Override
	public void visit(FactorSub_c factorSub_c) {
		factorSub_c.struct = Tab.charType;
	}

	@Override
	public void visit(FactorSub_var factorSub_var) {
		Struct t = factorSub_var.getDesignator().obj.getType();
		if (t.getKind() == Struct.Enum)
			factorSub_var.struct = Tab.intType;// enum kao int u izrazima
		else
			factorSub_var.struct = t;
	}

	@Override
	public void visit(FactorSub_meth factorSub_meth) {
		if (factorSub_meth.getDesignator().obj.getKind() != Obj.Meth) {
			report_error("Poziv neadekvatne metode: " + factorSub_meth.getDesignator().obj.getName(), factorSub_meth);
			factorSub_meth.struct = Tab.noType;
		} else {
			factorSub_meth.struct = factorSub_meth.getDesignator().obj.getType();
			List<Struct> fpList = new ArrayList<>();
			for (Obj local : factorSub_meth.getDesignator().obj.getLocalSymbols())
				if (local.getKind() == Obj.Var && local.getLevel() == 1 && local.getFpPos() == 1)
					fpList.add(local.getType());
			report_search(factorSub_meth.getDesignator().obj.getName(), factorSub_meth.getDesignator().obj,
					factorSub_meth);
			ActParCounter apc = new ActParCounter();
			factorSub_meth.getActParList().traverseBottomUp(apc);
			List<Struct> apList = apc.finalActParList;

			try {
				if (fpList.size() != apList.size())
					throw new Exception("Greska velicina");
				for (int i = 0; i < fpList.size(); i++) {
					Struct fpStruct = fpList.get(i);
					Struct apStruct = apList.get(i);
					if (!apStruct.assignableTo(fpStruct))
						throw new Exception("Greska tipovi");
				}
			} catch (Exception e) {
				report_error("[" + e.getMessage() + "]Nekompatibilnost parametara pri pozivu metode: "
						+ factorSub_meth.getDesignator().obj.getName(), factorSub_meth);
			}
		}
	}

	@Override
	public void visit(FactorSub_new_array factorSub_new_array) {
		if (!factorSub_new_array.getExpr().struct.equals(Tab.intType)) {
			report_error("Velicina niza nije tipa int.", factorSub_new_array);
			factorSub_new_array.struct = Tab.noType;
		} else
			factorSub_new_array.struct = new Struct(Struct.Array, currentType);
	}

	@Override
	public void visit(FactorSub_expr factorSub_expr) {
		factorSub_expr.struct = factorSub_expr.getExpr().struct;
	}

	// Factor
	@Override
	public void visit(Factor factor) {
		if (factor.getUnary() instanceof Unary_m) {
			if (factor.getFactorSub().struct.equals(Tab.intType))
				factor.struct = Tab.intType;
			else {
				report_error("Negacija ne int vrednosti", factor);
				factor.struct = Tab.noType;
			}
		} else
			factor.struct = factor.getFactorSub().struct;
	}

	// EXPR
	@Override
	public void visit(MulopFactorList_factor mulopFactorList_factor) {
		mulopFactorList_factor.struct = mulopFactorList_factor.getFactor().struct;
	}

	@Override
	public void visit(MulopFactorList_mul mulopFactorList_mul) {
		Struct left = mulopFactorList_mul.getMulopFactorList().struct;
		Struct right = mulopFactorList_mul.getFactor().struct;
		if (left.equals(Tab.intType) && right.equals(Tab.intType))
			mulopFactorList_mul.struct = Tab.intType;
		else {
			report_error("Mulop operacija ne int vrednosti.", mulopFactorList_mul);
			mulopFactorList_mul.struct = Tab.noType;
		}
	}

	@Override
	public void visit(Term term) {
		term.struct = term.getMulopFactorList().struct;
	}

	@Override
	public void visit(AddExpr_term addExpr_term) {
		addExpr_term.struct = addExpr_term.getTerm().struct;
	}

	@Override
	public void visit(AddExpr_terms addExpr_terms) {
		Struct left = addExpr_terms.getAddExpr().struct;
		Struct right = addExpr_terms.getTerm().struct;
		if (left.equals(Tab.intType) && right.equals(Tab.intType))
			addExpr_terms.struct = Tab.intType;
		else {
			report_error("Addop operacija ne int vrednosti.", addExpr_terms);
			addExpr_terms.struct = Tab.noType;
		}
	}

	@Override
	public void visit(Expr_add expr_add) {
		expr_add.struct = expr_add.getAddExpr().struct;
	}

	@Override
	public void visit(Expr_condition expr_condition) {
		Struct cond = expr_condition.getCondition().struct;
		Struct trueExp = expr_condition.getExpr().struct;
		Struct falseExp = expr_condition.getExpr1().struct;

		if (!cond.equals(boolType)) {
			report_error("Uslov u ternarnom operatoru (?:) mora biti bool.", expr_condition);
			expr_condition.struct = Tab.noType;
			return;
		}
		if (trueExp.assignableTo(falseExp))
			expr_condition.struct = falseExp;
		else if (falseExp.assignableTo(trueExp))
			expr_condition.struct = trueExp;
		else {
			report_error("Tipovi izraza u (?:) nisu isti.", expr_condition);
			expr_condition.struct = Tab.noType;
		}
	}

	// Designator statements
	@Override
	public void visit(DesignatorStatement_assign designatorStatement_assign) {
		int kind = designatorStatement_assign.getDesignator().obj.getKind();
		if (kind != Obj.Var && kind != Obj.Elem && kind != Obj.Fld)
			report_error(
					"Dodela u neadekvatnu promenljivu: " + designatorStatement_assign.getDesignator().obj.getName(),
					designatorStatement_assign);
		else {
			Struct dst = designatorStatement_assign.getDesignator().obj.getType();
			Struct src = designatorStatement_assign.getExpr().struct;

			if (src.assignableTo(dst))
				return;
			if (dst.getKind() == Struct.Enum && src.equals(Tab.intType))
				return;
			report_error("Neadekvatna dodela vrednosti u promenljivu: "
					+ designatorStatement_assign.getDesignator().obj.getName(), designatorStatement_assign);
		}
	}

	@Override
	public void visit(DesignatorStatement_inc designatorStatement_inc) {
		report_search(designatorStatement_inc.getDesignator().obj.getName(),
				designatorStatement_inc.getDesignator().obj, designatorStatement_inc);
		int kind = designatorStatement_inc.getDesignator().obj.getKind();
		if (kind != Obj.Var && kind != Obj.Elem)
			report_error("INC neadekvatne promenljive: " + designatorStatement_inc.getDesignator().obj.getName(),
					designatorStatement_inc);
		else if (!designatorStatement_inc.getDesignator().obj.getType().equals(Tab.intType))
			report_error("INC ne int promenljive: " + designatorStatement_inc.getDesignator().obj.getName(),
					designatorStatement_inc);
	}

	@Override
	public void visit(DesignatorStatement_dec designatorStatement_dec) {
		report_search(designatorStatement_dec.getDesignator().obj.getName(),
				designatorStatement_dec.getDesignator().obj, designatorStatement_dec);
		int kind = designatorStatement_dec.getDesignator().obj.getKind();
		if (kind != Obj.Var && kind != Obj.Elem)
			report_error("DEC neadekvatne promenljive: " + designatorStatement_dec.getDesignator().obj.getName(),
					designatorStatement_dec);
		else if (!designatorStatement_dec.getDesignator().obj.getType().equals(Tab.intType))
			report_error("DEC ne int promenljive: " + designatorStatement_dec.getDesignator().obj.getName(),
					designatorStatement_dec);
	}

	@Override
	public void visit(DesignatorStatement_actpars designatorStatement_actpars) {
		if (designatorStatement_actpars.getDesignator().obj.getKind() != Obj.Meth)
			report_error("Poziv neadekvatne metode: " + designatorStatement_actpars.getDesignator().obj.getName(),
					designatorStatement_actpars);
		else {
			List<Struct> fpList = new ArrayList<>();
			for (Obj local : designatorStatement_actpars.getDesignator().obj.getLocalSymbols())
				if (local.getKind() == Obj.Var && local.getLevel() == 1 && local.getFpPos() == 1)
					fpList.add(local.getType());
			report_search(designatorStatement_actpars.getDesignator().obj.getName(),
					designatorStatement_actpars.getDesignator().obj, designatorStatement_actpars);
			ActParCounter apc = new ActParCounter();
			designatorStatement_actpars.getActParList().traverseBottomUp(apc);
			List<Struct> apList = apc.finalActParList;

			try {
				if (fpList.size() != apList.size())
					throw new Exception("Greska velicina");
				for (int i = 0; i < fpList.size(); i++) {
					Struct fpStruct = fpList.get(i);
					Struct apStruct = apList.get(i);
					if (!apStruct.assignableTo(fpStruct))
						throw new Exception("Greska tipovi");
				}
			} catch (Exception e) {
				report_error(
						"[" + e.getMessage() + "]Nekompatibilnost parametara pri pozivu metode: "
								+ designatorStatement_actpars.getDesignator().obj.getName(),
						designatorStatement_actpars);
			}
		}
	}

	// Statement
	@Override
	public void visit(Statement_return1 statement_return1) {
		returnHappened = true;
		if (currentMethod.getType() != Tab.noType)
			report_error("Deogodio se nevalidan return unutar metode: " + currentMethod.getName(), statement_return1);
	}

	@Override
	public void visit(Statement_return2 statement_return2) {
		returnHappened = true;
		if (!currentMethod.getType().equals(statement_return2.getExpr().struct))
			report_error("Deogodio se nevalidan return unutar metode: " + currentMethod.getName(), statement_return2);
	}

	@Override
	public void visit(Statement_read statement_read) {
		int kind = statement_read.getDesignator().obj.getKind();
		Struct type = statement_read.getDesignator().obj.getType();
		if (kind != Obj.Var && kind != Obj.Elem && kind != Obj.Fld)
			report_error("Read operacija neadekvatne promenljive: " + statement_read.getDesignator().obj.getName(),
					statement_read);
		else if (!type.equals(Tab.intType) && !type.equals(Tab.charType) && !type.equals(boolType))
			report_error("Read operacija ne int/char/bool promenljive: " + statement_read.getDesignator().obj.getName(),
					statement_read);
	}

	@Override
	public void visit(Statement_print1 statement_print1) {
		Struct type = statement_print1.getExpr().struct;
		if (!type.equals(Tab.intType) && !type.equals(Tab.charType) && !type.equals(boolType))
			report_error("Print operacija ne int/char/bool izraza.", statement_print1);
	}

	@Override
	public void visit(Statement_print2 statement_print2) {
		Struct type = statement_print2.getExpr().struct;
		if (!type.equals(Tab.intType) && !type.equals(Tab.charType) && !type.equals(boolType))
			report_error("Print operacija ne int/char/bool izraza.", statement_print2);
	}

	@Override
	public void visit(ForNonterm forNonterm) {
		loopCnt++;
	}

	@Override
	public void visit(Statement_for statement_for) {
		loopCnt--;
	}

	@Override
	public void visit(SwitchNonterm switchNonterm) {
		switchCnt++;
		caseValues = new HashSet<>();
	}

	@Override
	public void visit(Statement_switch statement_switch) {
		if (!statement_switch.getExpr().struct.equals(Tab.intType))
			report_error("Expr u switch naredbi mora biti int.", statement_switch);
		switchCnt--;
		caseValues = null;
	}

	@Override
	public void visit(Statement_break statement_break) {
		if (loopCnt == 0 && switchCnt == 0)
			report_error("Break naredba se ne nalazi unutar tela petlje ili switch-a.", statement_break);
	}

	@Override
	public void visit(Statement_continue statement_continue) {
		if (loopCnt == 0)
			report_error("Continue naredba se ne nalazi unutar tela petlje.", statement_continue);
	}

	@Override
	public void visit(CaseItem caseItem) {
		int v = caseItem.getN1();
		if (caseValues != null)
			if (!caseValues.add(v))
				report_error("Dvostruka case konstanta u switch-u: " + v, caseItem);
	}

	// Condition
	@Override
	public void visit(CondFact_expr condFact_expr) {
		if (!condFact_expr.getAddExpr().struct.equals(boolType)) {
			report_error("Logicki operand nije tipa bool", condFact_expr);
			condFact_expr.struct = Tab.noType;
		} else
			condFact_expr.struct = boolType;
	}

	@Override
	public void visit(CondFact_rel condFact_rel) {
		Struct left = condFact_rel.getAddExpr().struct;
		Struct right = condFact_rel.getAddExpr1().struct;
		if (left.compatibleWith(right)) {
			if (left.isRefType() || right.isRefType()) {
				if (condFact_rel.getRelop() instanceof Relop_eq || condFact_rel.getRelop() instanceof Relop_ne)
					condFact_rel.struct = boolType;
				else {
					report_error("Poredjenje ref tipova sa neadekvatnim rel operatorom.", condFact_rel);
					condFact_rel.struct = Tab.noType;
				}
			} else
				condFact_rel.struct = boolType;
		} else {
			report_error("Logicki operandi nisu kompatibilni", condFact_rel);
			condFact_rel.struct = Tab.noType;
		}
	}

	@Override
	public void visit(CondFactList_fact condFactList_fact) {
		condFactList_fact.struct = condFactList_fact.getCondFact().struct;
	}

	@Override
	public void visit(CondFactList_and condFactList_and) {
		Struct left = condFactList_and.getCondFactList().struct;
		Struct right = condFactList_and.getCondFact().struct;
		if (left.equals(boolType) && right.equals(boolType))
			condFactList_and.struct = boolType;
		else {
			report_error("AND operacija ne bool vrednosti.", condFactList_and);
			condFactList_and.struct = Tab.noType;
		}
	}

	@Override
	public void visit(CondTerm condTerm) {
		condTerm.struct = condTerm.getCondFactList().struct;
	}

	@Override
	public void visit(CondTermList_term condTermList_term) {
		condTermList_term.struct = condTermList_term.getCondTerm().struct;
	}

	@Override
	public void visit(CondTermList_or condTermList_or) {
		Struct left = condTermList_or.getCondTermList().struct;
		Struct right = condTermList_or.getCondTerm().struct;
		if (left.equals(boolType) && right.equals(boolType))
			condTermList_or.struct = boolType;
		else {
			report_error("OR operacija ne bool vrednosti.", condTermList_or);
			condTermList_or.struct = Tab.noType;
		}
	}

	@Override
	public void visit(Condition condition) {
		condition.struct = condition.getCondTermList().struct;
		if (!condition.struct.equals(boolType)) {
			report_error("Uslov nije tipa bool", condition);
		}
	}
	
	//goto + label
	private HashSet<String> setOfLabels = null;
	private HashSet<String> setOfGoToLabels = null;
	
	@Override
	public void visit(Label label) {
		if(!setOfLabels.add(label.getI1()))
			report_error("Dvostruka definicja labele: " + label.getI1(), label);
	}
	
	@Override
	public void visit(Statement_goto statement_goto) {
		setOfGoToLabels.add(statement_goto.getI1());
	}
	
	//do
	@Override
	public void visit(DoNonterm doNonterm) {
	    loopCnt++;
	}

	@Override
	public void visit(Statement_do statement_do) {
	    loopCnt--;
	}

}
