import pandas as pd
import numpy as np

# This function writes the top repos based on sort_col to the given file using criterion as part of the header
def write_top_repos(file, criterion, df, sort_col, top=50):
    file.write(f'Top {top} w.r.t {criterion}:\n')
    sorted_df = df.sort_values(by=sort_col, ascending=False)
    for i in range(min(df.shape[0],top)):
        url = sorted_df['URL'].iloc[i]
        file.write(str(i+1) + '. ' + url + ' (' + str(sorted_df[sort_col].iloc[i]) + ')\n')
    file.write('\n')

def main():
    df = pd.read_csv("src/main/resources/stats.csv")

    # Small initial filter
    df = df[(df['Total LOC'] > 500) & (df['Aspect LOC'] > 100) & (df['Aspects'] > 1)]
    
    #df['code_ratio'] = df['Aspect LOC'] / df['Total LOC']

    # Measurement 1: Declare precedence statements compared to wildcards
    df['prec_wild_ratio'] = df['Declare Precedence'] / ((df['Wildcards'] + 1) * np.log(df['Aspect LOC'] / 1000))

    # Measurement 2: Aspect references normalized by the size of the repo
    df['aspect_references_ratio'] = df['Aspect References'] / np.log(df['Aspect LOC'] / 1000)

    # Measurement 3: The abstract aspect hierarchy
    extending_ratio = df['Extending Aspects'] / (df['Abstract Aspects'] + 1)
    df['aspect_hierarchy'] = extending_ratio / ((df['Wildcards'] + 1) * np.log(df['Aspect LOC'] / 1000))
    
    # Measurement 4: Combine all three measurements
    df['spl_score'] = (df['prec_wild_ratio'].rank(pct=True) + 
                       df['aspect_references_ratio'].rank(pct=True) +
                       df['aspect_hierarchy'].rank(pct=True)) / 3


    # Writing the results to a file
    with open("src/main/resources/filteredRepos.txt", "w") as file:
        write_top_repos(file, criterion='precedence wildcard ratio', df=df, sort_col='prec_wild_ratio')
        write_top_repos(file, criterion='aspect referencing other aspects', df=df, sort_col='aspect_references_ratio')
        write_top_repos(file, criterion='abstract aspect hierarchy', df=df, sort_col='aspect_hierarchy')
        write_top_repos(file, criterion='combined score', df=df, sort_col='spl_score') 



if __name__ == "__main__":
    main()