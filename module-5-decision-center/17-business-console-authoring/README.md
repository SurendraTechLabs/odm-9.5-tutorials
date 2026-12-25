# Video 17: Writing rules in the browser

Video: https://youtu.be/DffNPUK2m6k

- `loan-lab-17-start.zip`: the state after video 16 (minimum income 25,000). You only need it if you did not follow video 16. Import it into Rule Designer 9.5 and publish it to Decision Center.
- `loan-lab-17-finished.zip`: the state after this video (minimum income 20,000, education rate 2.5).
- `loan-lab-17-solution.zip`: the finished project with a solution for "Your turn".

## In the video

1. Search for "income" and open the rule "1-2 income". Change 25,000 to 20,000 in the condition and in the message. Save with a comment.
2. Open the table "2 interest rate". Change the rate for education from 2.7 to 2.5. Check the table with the small round arrow, then save.
3. Show the ruleflow with the filter "Types".
4. Look at the timeline of the income rule, and compare the last two versions.

## Your turn

For a car loan, the yearly income must be at least 30,000. Create the rule in the package `check`, in the browser.

<details>
<summary>Show the answer</summary>

Name: 1-7 car income

    definitions
        set 'borrower' to the borrower of 'the loan' ;
    if
        the type of 'the loan' is "Car"
        and the yearly income of 'borrower' is less than 30,000
    then
        reject 'the loan' because "1.7: the yearly income is below 30,000 for a car loan" ;

</details>
