package com.analyzer;

import java.util.ArrayList;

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
import org.aspectj.org.eclipse.jdt.core.dom.PointcutDesignator;
import org.aspectj.org.eclipse.jdt.core.dom.ReferencePointcut;
import org.aspectj.org.eclipse.jdt.core.dom.TypeDeclaration;

// This class is used to walk over the AST. 
// By overriding methods, we can easily count certain nodes.
public class MetricsVisitor extends AjASTVisitor {
	private String source;
	private boolean gatherNames;
	private ArrayList<String> aspectNames;
	private long[] metrics = new long[Constants.NR_METRICS];

	// Constructor for obtaining the names of aspects
	public MetricsVisitor(String source) {
		this.source = source;
		gatherNames = true;
		aspectNames = new ArrayList<String>();
	}

	// Constructor when names should not be gathered and are thus given
	public MetricsVisitor(String source, ArrayList<String> aspectNames) {
		this.source = source;
		gatherNames = false;
		this.aspectNames = aspectNames;
	}

    @Override
	public boolean visit(TypeDeclaration node) {
		AjTypeDeclaration aspect = (AjTypeDeclaration) node;
		if (aspect.isAspect()) {
			if(gatherNames) {
				String name = aspect.getName().getIdentifier();
				aspectNames.add(name);
			}
            metrics[Constants.NR_ASPECTS_IDX]++;
        }
        return super.visit(node);
    }

    @Override
	public boolean visit(BeforeAdviceDeclaration node) {
		metrics[Constants.NR_BEFORE_IDX]++;
		checkAnonymousPointcut(node);
		metrics[Constants.NR_WILDCARD_IDX] += getWildcards(node.getPointcut());
		if(!gatherNames)
			metrics[Constants.NR_ASPECT_REFERENCES_IDX] += getAspectReferences(node.getPointcut());

		return super.visit(node);
	}
	@Override
	public boolean visit(AroundAdviceDeclaration node) {
		metrics[Constants.NR_AROUND_IDX]++;
		checkAnonymousPointcut(node);
		metrics[Constants.NR_WILDCARD_IDX] += getWildcards(node.getPointcut());
		if(!gatherNames)
			metrics[Constants.NR_ASPECT_REFERENCES_IDX] += getAspectReferences(node.getPointcut());

		return super.visit(node);
	}
	@Override
	public boolean visit(AfterAdviceDeclaration node) {
		metrics[Constants.NR_AFTER_IDX]++;
		checkAnonymousPointcut(node);
		metrics[Constants.NR_WILDCARD_IDX] += getWildcards(node.getPointcut());
		if(!gatherNames)
			metrics[Constants.NR_ASPECT_REFERENCES_IDX] += getAspectReferences(node.getPointcut());

		return super.visit(node);
	}

    @Override
	public boolean visit(PointcutDeclaration node) {
		metrics[Constants.NR_POINTCUT_IDX]++;
		metrics[Constants.NR_WILDCARD_IDX] += getWildcards(node.getDesignator());
		if(!gatherNames)
			metrics[Constants.NR_ASPECT_REFERENCES_IDX] += getAspectReferences(node.getDesignator());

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

	/*@Override
    public boolean visit(IdentifierTypePattern node) {
		String str = node.getTypePatternExpression();
		if(str == null)
			return super.visit(node);
		System.out.println("ITP: " + str);
		int test = str.split("\\*").length;
		int test1 = str.split("\\.\\.").length;
		int test2 = str.split("\\+").length;
		metrics[Constants.NR_WILDCARD_IDX] += test + test1 + test2;
        return super.visit(node);
    }

	@Override
	public boolean visit(SignaturePattern node) {
		System.out.println("!!!!!!!!!!!!!!!");
		String str = node.getDetail();
		System.out.println("SP: " + str);
		int test = str.split("*").length;
		int test1 = str.split("..").length;
		int test2 = str.split("+").length;
		metrics[Constants.NR_WILDCARD_IDX] += test + test1 + test2;
        return super.visit(node);
	}*/

	// Getter for the names
	public ArrayList<String> getAspectNames(){
		return aspectNames;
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

	// This function counts the number of wildcards in the given pointcut
	public int getWildcards(PointcutDesignator pd) {
		int start = pd.getStartPosition();
		int end = start + pd.getLength();
		String pattern = source.substring(start, end);
		
		int nrStars = pattern.split("\\*").length - 1;
		int nrEllipses = pattern.split("\\.\\.").length - 1;
		int nrPlus = pattern.split("\\+").length - 1;

		if(nrStars + nrEllipses + nrPlus > 0 && !gatherNames)
			System.out.println(pattern);
		
		return nrStars + nrEllipses + nrPlus;

		/*
		if(pd instanceof DefaultPointcut){
			DefaultPointcut dp = (DefaultPointcut) pd;
			String pattern = dp.getDetail();

			int nrStars = pattern.split("\\*").length - 1;
			int nrEllipses = pattern.split("\\.\\.").length - 1;
			int nrPlus = pattern.split("\\+").length - 1;
			
			return nrStars + nrEllipses + nrPlus;
		}
		if(pd instanceof AndPointcut){
			AndPointcut dp = (AndPointcut) pd;
			String pattern = "";

			int nrStars = pattern.split("\\*").length - 1;
			int nrEllipses = pattern.split("\\.\\.").length - 1;
			int nrPlus = pattern.split("\\+").length - 1;
			
			return nrStars + nrEllipses + nrPlus;
		}

		return 0;*/
	}

	// This function counts the number of aspects that the pointcut refers to
	public int getAspectReferences(PointcutDesignator pd) {
		int start = pd.getStartPosition();
		int end = start + pd.getLength();
		String pattern = source.substring(start, end);

		int count = 0;
		for(String name : aspectNames)
			count += pattern.matches(".*\\b" + name + "\\b.*") ? 1 : 0;

		return count;
	}
}
