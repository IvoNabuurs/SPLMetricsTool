import pandas as pd

def main():
    df = pd.read_csv("src/main/resources/stats.csv")
    
    df['wildcard_ratio'] = df['Wildcards'] / df['Aspect LOC']
    df['wildcard_ratio'] = df['wildcard_ratio'].fillna(0)

    df['prec_wild_ratio'] = df['Declare Precedence'] / df['wildcard_ratio']
    df['prec_wild_ratio'] = df['prec_wild_ratio'].fillna(df['Declare Precedence'] * df['Aspect LOC'])

    with open("src/main/resources/filteredRepos.txt", "w") as file:
        file.write("Top 10 repos based on declare-precedence wildcard ratio:\n")
        sorted_df = df.sort_values(by="prec_wild_ratio", ascending=False)
        for i in range(min(df.shape[0],10)):
            url = sorted_df['URL'][i]
            file.write(url + " (" + str(sorted_df['prec_wild_ratio'][i]) + ")\n")


    #df['code_ratio'] = df['Aspect LOC'] / df['Total LOC']
    #df['code_ratio'] = df['code_ratio'].fillna(0)

    print(df.to_string()) 
    
    



if __name__ == "__main__":
    main()