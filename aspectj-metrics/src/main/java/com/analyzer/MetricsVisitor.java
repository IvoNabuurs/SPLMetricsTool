package com.analyzer;

import java.lang.reflect.Modifier;
import java.util.ArrayList;

import org.aspectj.org.eclipse.jdt.core.dom.ASTNode;
import org.aspectj.org.eclipse.jdt.core.dom.AdviceDeclaration;
import org.aspectj.org.eclipse.jdt.core.dom.AfterAdviceDeclaration;
import org.aspectj.org.eclipse.jdt.core.dom.AjASTVisitor;
import org.aspectj.org.eclipse.jdt.core.dom.AjTypeDeclaration;
import org.aspectj.org.eclipse.jdt.core.dom.AroundAdviceDeclaration;
import org.aspectj.org.eclipse.jdt.core.dom.AspectDeclaration;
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
		if(node instanceof AjTypeDeclaration){
			AjTypeDeclaration aspectType = (AjTypeDeclaration) node;
			if(aspectType.isAspect()) {
				if(gatherNames) {
					String name = aspectType.getName().getIdentifier();
					aspectNames.add(name);
				}
				AspectDeclaration aspect = (AspectDeclaration) node;
				boolean isAbstract = Modifier.isAbstract(aspect.getModifiers());
				if(isAbstract)
					metrics[Constants.NR_ABSTRACT_ASPECTS_IDX]++;
				else if(aspect.getSuperclassType() != null)
					metrics[Constants.NR_EXTENDING_ASPECTS_IDX]++;
				metrics[Constants.NR_ASPECTS_IDX]++;
			}
		}
        return super.visit(node);
    }

    @Override
	public boolean visit(BeforeAdviceDeclaration node) {
		metrics[Constants.NR_ADVICE_IDX]++;
		metrics[Constants.NR_BEFORE_IDX]++;
		checkAnonymousPointcut(node);
		metrics[Constants.NR_WILDCARD_IDX] += getWildcards(node.getPointcut());
		if(!gatherNames)
			metrics[Constants.NR_ASPECT_REFERENCES_IDX] += getAspectReferences(node.getPointcut());

		return super.visit(node);
	}
	@Override
	public boolean visit(AroundAdviceDeclaration node) {
		metrics[Constants.NR_ADVICE_IDX]++;
		metrics[Constants.NR_AROUND_IDX]++;
		checkAnonymousPointcut(node);
		metrics[Constants.NR_WILDCARD_IDX] += getWildcards(node.getPointcut());
		if(!gatherNames)
			metrics[Constants.NR_ASPECT_REFERENCES_IDX] += getAspectReferences(node.getPointcut());

		return super.visit(node);
	}
	@Override
	public boolean visit(AfterAdviceDeclaration node) {
		metrics[Constants.NR_ADVICE_IDX]++;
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
		if(Modifier.isAbstract(node.getModifiers()))
			metrics[Constants.NR_ABSTRACT_POINTCUT_IDX]++;

		return super.visit(node);
	}

    @Override
	public boolean visit(InterTypeFieldDeclaration node) {
		metrics[Constants.NR_ITDS_IDX]++;
		metrics[Constants.NR_ITD_FIELD_IDX]++;
        return super.visit(node);
	}

    @Override
	public boolean visit(InterTypeMethodDeclaration node) {
		metrics[Constants.NR_ITDS_IDX]++;
		metrics[Constants.NR_ITD_METHOD_IDX]++;
        return super.visit(node);
	}

    @Override
	public void preVisit(ASTNode node) {
		if(node instanceof DeclareDeclaration) {
			metrics[Constants.NR_ITDS_IDX]++;
			metrics[Constants.NR_ITD_DECLARE_IDX]++;
		}
        super.preVisit(node);
	}
	
	@Override
	public boolean visit(DeclarePrecedenceDeclaration node) {
		metrics[Constants.NR_ITD_PRECEDENCE_IDX]++;
        return super.visit(node);
	}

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
		if(start == -1 || end == -1)
			return 0;

		String pattern = source.substring(start, end);
		
		int nrStars = pattern.split("\\*").length - 1;
		int nrEllipses = pattern.split("\\.\\.").length - 1;
		int nrPlus = pattern.split("\\+").length - 1;
		
		return nrStars + nrEllipses + nrPlus;
	}

	// This function counts the number of aspects that the pointcut refers to
	public int getAspectReferences(PointcutDesignator pd) {
		int start = pd.getStartPosition();
		int end = start + pd.getLength();
		if(start == -1 || end == -1)
			return 0;

		String pattern = source.substring(start, end);

		int count = 0;
		for(String name : aspectNames)
			count += pattern.matches(".*\\b" + name + "\\b.*") ? 1 : 0;

		return count;
	}
}