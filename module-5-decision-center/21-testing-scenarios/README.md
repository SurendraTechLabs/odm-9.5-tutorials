# Video 21: Testing with Excel

Video: https://youtu.be/BSFpxuwaOlU

- `loan-lab-21-start.zip`: the start project. One rule has a mistake on purpose.
- `loan-lab-21-finished.zip`: the same project with the repaired rule.
- `loan scenarios.xlsx`: ten customers. One expected result is wrong on purpose.
- `loan scenarios repaired.xlsx`: the same file, repaired.
- `loan scenarios solution.xlsx`: with the three customers of "Your turn".

## Before you start

This lab uses a fresh copy of `loan-service`, because the Java model has changed. Decision Center cannot import it while your old `loan-service` is still there. The rules of video 20 are in its lab files, but a deleted service is gone with its releases and its whole history. So look first at what you would lose.

1. Library, small arrow beside `loan-service`, Delete.
2. Library, icon "Import Decision Service", choose `loan-lab-21-start.zip`, Import. You do not need Eclipse.

What is new in the model (it is prepared in the start project):

- In the BOM, one constructor of `Loan`, `Borrower` and `Debt` is marked. In Rule Designer, the check box is called "Testing and simulation constructor".
- The names of its arguments are the names of the attributes. Otherwise Decision Center gives an error when you download the file.
- `Borrower` has a method `setDebts`. So the debts are an optional column, and people without debts work too.
- The compiled Java model is inside the project (`resources/xom-libraries`). The test server needs it. When you change the Java classes, publish again from Rule Designer.

## In the video

1. `loan-service`, main, tab Tests, Test Suites, icon "Generate Scenario File" beside the plus. Open "the loan", tick approved, interest rate and fee. Download with the icon at the top right.
2. Fill in the file, or take `loan scenarios.xlsx`. An arrow in a column name means: write a name here, the details are in the sheet with that name. In the sheet Scenarios, leave approved, fee and interest rate empty. Never change the columns.
3. Plus: test suite "ten customers", choose the file, "Save and Run", Create New Version, OK. The result is under Reports: 80 %.
4. Greta: policy 1.5 allows two unpaid debts, but the rule says "at least 2". Repair the rule `1-5 number of debts`: "more than 2".
5. Bruno: a car for exactly 80,000 is allowed since amendment 1. The expected result is wrong. Right is: approved, fee 180, rate 5.5.
6. Pencil at the test suite, choose `loan scenarios repaired.xlsx`, "Save and Run": 100 %.

## The ten customers

| Name | Loan | Amount | Yearly income | Country | Unpaid debts | Approved | Rate | Fee |
|---|---|---|---|---|---|---|---|---|
| Anna | Home | 200,000 | 90,000 | DE | | yes | 3.3 | 650 |
| Bruno | Car | 80,000 | 90,000 | FR | | yes | 5.5 | 180 |
| Carla | Car | 80,001 | 90,000 | FR | | no | 0 | 0 |
| David | Education | 45,000 | 30,000 | IN | | yes | 2.5 | 0 |
| Emma | Car | 10,000 | 19,999 | DE | | no | 0 | 0 |
| Felix | Personal | 14,999 | 100,000 | US | 40,000 | yes | 9.4 | 60 |
| Greta | Home | 100,000 | 90,000 | DE | 1,000 and 2,000 | yes | 3.6 | 650 |
| Hugo | Home | 100,000 | 90,000 | DE | 1,000, 2,000 and 3,000 | no | 0 | 0 |
| Ines | Personal | 50,000 | 45,000 | DE | | no | 0 | 0 |
| Jonas | Home | 600,000 | 300,000 | DE | | yes | 3.1 | 1,200 |

## Your turn

Add three customers: one with a personal loan of exactly one yearly income, one who breaks two rules at the same time, and one from Germany with a car. Write the expected results from the policy, and run the suite.

<details>
<summary>Show the answer</summary>

There are many right answers. These three are in `loan scenarios solution.xlsx`; the suite then shows 13 of 13:

| Name | Loan | Amount | Yearly income | Country | Approved | Rate | Fee | Why |
|---|---|---|---|---|---|---|---|---|
| Kim | Personal | 45,000 | 45,000 | DE | yes | 8.1 | 60 | exactly one yearly income is allowed |
| Leo | Car | 80,001 | 19,999 | FR | no | 0 | 0 | above the car limit, and the income is too low |
| Mia | Car | 20,000 | 50,000 | DE | yes | 6.2 | 120 | a normal car loan in Germany |

</details>
