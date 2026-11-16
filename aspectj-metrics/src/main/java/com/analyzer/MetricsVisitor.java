package com.analyzer;

import org.aspectj.org.eclipse.jdt.core.dom.ASTNode;
import org.aspectj.org.eclipse.jdt.core.dom.AfterAdviceDeclaration;
import org.aspectj.org.eclipse.jdt.core.dom.AjASTVisitor;
import org.aspectj.org.eclipse.jdt.core.dom.AjTypeDeclaration;
import org.aspectj.org.eclipse.jdt.core.dom.AroundAdviceDeclaration;
import org.aspectj.org.eclipse.jdt.core.dom.BeforeAdviceDeclaration;
import org.aspectj.org.eclipse.jdt.core.dom.DeclareDeclaration;
import org.aspectj.org.eclipse.jdt.core.dom.InterTypeFieldDeclaration;
import org.aspectj.org.eclipse.jdt.core.dom.InterTypeMethodDeclaration;
import org.aspectj.org.eclipse.jdt.core.dom.PointcutDeclaration;
import org.aspectj.org.eclipse.jdt.core.dom.TypeDeclaration;

// This class is used to walk over the AST. 
// By overriding methods, we can easily count certain nodes.
public class MetricsVisitor extends AjASTVisitor {
	private long[] metrics = new long[Constants.NR_METRICS];

    @Override
	public boolean visit(TypeDeclaration node) {
		if (((AjTypeDeclaration)node).isAspect()) {
            metrics[Constants.NR_ASPECTS_IDX]++;
        }
        return super.visit(node);
    }

    @Override
	public boolean visit(BeforeAdviceDeclaration node) {
		metrics[Constants.NR_BEFORE_IDX]++;
		return super.visit(node);
	}
	@Override
	public boolean visit(AroundAdviceDeclaration node) {
		metrics[Constants.NR_AROUND_IDX]++;
		return super.visit(node);
	}
	@Override
	public boolean visit(AfterAdviceDeclaration node) {
		metrics[Constants.NR_AFTER_IDX]++;
		return super.visit(node);
	}

    @Override
	public boolean visit(PointcutDeclaration node) {
		metrics[Constants.NR_POINTCUT_IDX]++;
		return super.visit(node);
	}

    @Override
	public boolean visit(InterTypeFieldDeclaration node) {
		metrics[Constants.NR_ITD_FIELD_IDX]++;
        return super.visit(node);
	}

    @Override
	public boolean visit(InterTypeMethodDeclaration node) {
		metrics[Constants.NR_ITD_METHOD_IDX]++;
        return super.visit(node);
	}

    @Override
	public void preVisit(ASTNode node) {
		if(node instanceof DeclareDeclaration)
			metrics[Constants.NR_ITD_DECLARE_IDX]++;
        super.preVisit(node);
	}

	public long[] getMetrics(){
		return metrics;
	}
}
