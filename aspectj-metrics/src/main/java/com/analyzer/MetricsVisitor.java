package com.analyzer;

import org.aspectj.org.eclipse.jdt.core.dom.ASTNode;
import org.aspectj.org.eclipse.jdt.core.dom.AdviceDeclaration;
import org.aspectj.org.eclipse.jdt.core.dom.AfterAdviceDeclaration;
import org.aspectj.org.eclipse.jdt.core.dom.AjASTVisitor;
import org.aspectj.org.eclipse.jdt.core.dom.AjTypeDeclaration;
import org.aspectj.org.eclipse.jdt.core.dom.AroundAdviceDeclaration;
import org.aspectj.org.eclipse.jdt.core.dom.BeforeAdviceDeclaration;
import org.aspectj.org.eclipse.jdt.core.dom.DeclareDeclaration;
import org.aspectj.org.eclipse.jdt.core.dom.DeclarePrecedenceDeclaration;
import org.aspectj.org.eclipse.jdt.core.dom.InterTypeFieldDeclaration;
import org.aspectj.org.eclipse.jdt.core.dom.InterTypeMethodDeclaration;
import org.aspectj.org.eclipse.jdt.core.dom.PointcutDeclaration;
import org.aspectj.org.eclipse.jdt.core.dom.ReferencePointcut;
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
		checkAnonymousPointcut(node);
		return super.visit(node);
	}
	@Override
	public boolean visit(AroundAdviceDeclaration node) {
		metrics[Constants.NR_AROUND_IDX]++;
		checkAnonymousPointcut(node);
		return super.visit(node);
	}
	@Override
	public boolean visit(AfterAdviceDeclaration node) {
		metrics[Constants.NR_AFTER_IDX]++;
		checkAnonymousPointcut(node);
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
	
	@Override
	public boolean visit(DeclarePrecedenceDeclaration node) {
		metrics[Constants.NR_ITD_PRECEDENCE_IDX]++;
        return super.visit(node);
	}

	// Getter for the metrics
	public long[] getMetrics(){
		return metrics;
	}

	// This function checks whether the pointcut linked to the given advice node
	// is a simple reference to a defined pointcut. If that is case the pointcut
	// counter is not incremented, otherwise it is.
	public void checkAnonymousPointcut(AdviceDeclaration node){
		if(!(node.getPointcut() instanceof ReferencePointcut))
			metrics[Constants.NR_POINTCUT_IDX]++;
	}
}
