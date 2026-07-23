# Credit Score Simulator

## An Explainable Credit Assessment Application

Credit Score Simulator is a Java desktop application that allows a user to create fictional borrower profiles, add credit accounts to those profiles, and generate a simulated credit score. The score will be based on credit factors such as payment history, credit utilization, and length of credit history. The application will also explain how each factor affected the final score.

This application is intended for students and people who want to understand the basic factors that may influence a credit score. This project interests me because I am interested in Fintech, economics, and financial systems.  I want to learn how financial information can be represented using Java classes and transformed into an understandable credit assessment.

The application will allow users to:

- create fictional borrower profiles
- add multiple credit accounts to a borrower
- view all borrower profiles
- calculate a simulated credit score
- view an explanation of the score

## First Milestone Scope

The first version is intentionally small enough for a CPSC 210 project. It is a console application with three model
classes and one user-interface class. It has no database, web service, login system, machine learning, or connection to
real credit bureaus.

The simulated score ranges from 300 to 850 and uses only three simplified factors:

- payment history: up to 220 points based on the number of missed payments
- credit utilization: up to 220 points based on total balance divided by total credit limit
- credit history: up to 110 points based on the age of the oldest account

The application starts with a base score of 300. These point values are an educational design for this project and are
not the formulas used by Equifax, Experian, TransUnion, FICO, CapitalOne, or any lender.

## User Stories

- As a user, I want to be able to add a borrower profile to my credit assessment system.
- As a user, I want to be able to view all borrower profiles in my credit assessment system.
- As a user, I want to be able to add multiple credit accounts to a selected borrower profile.
- As a user, I want to be able to generate an explainable simulated credit score for a selected borrower.
- As a user, I want the option to save all borrower profiles and their credit accounts so I can continue later.
- As a user, I want the option to load my saved borrower profiles and accounts and continue where I left off.

## Running the Application

You will run "ui.Main" from VS Code, then use numbered console menu to create a borrower, add one or more accounts, and generate
a score and explanation.
