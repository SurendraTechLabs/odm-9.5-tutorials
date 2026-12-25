# Video 18: Branches, snapshots and merging

Video: https://youtu.be/FA3O4QB7e0M

- `loan-lab-18-start.zip`: the state after video 17 (car loans up to 60,000, education up to 40,000, large car loans 5.7 %). You only need it if you did not follow video 17. Import it into Rule Designer 9.5 and publish it to Decision Center.
- `loan-lab-18-finished.zip`: `main` at the end of this video (car 70,000, education 45,000, large car loans 5.5 %).
- `loan-lab-18-solution.zip`: `main` after "Your turn".

A zip holds one state of the project. Branches and snapshots live only in Decision Center, so you create them yourself, as in the video.

## In the video

1. On `main`, take a snapshot: "Before spring campaign".
2. Create the branch "spring campaign". Its parent is `main`.
3. In the branch: car loans from 60,000 to 70,000 in the rule "1-3 type limits", and the rate for large car loans from 5.7 to 5.5.
4. On `main`: education loans from 40,000 to 45,000, in the same rule.
5. On `main`, merge with "spring campaign". Choose "Only to main". The table is updated. The rule is a conflict: keep "do not modify", and tick the snapshots.
6. Edit the rule on `main` by hand, so that both changes are in it: car 70,000 and education 45,000.
7. Compare the first snapshot with the current state: two updated items.

## Your turn

Take a snapshot. Create the branch "summer campaign", and raise the limit for personal loans to 80,000 there. On `main`, change the reason text of the same rule. Then merge.

<details>
<summary>Show the answer</summary>

Both sides changed the rule "1-3 type limits", so it is a conflict. There are two good ways:

- Keep the rule of `main` ("do not modify"), and then change 75,000 to 80,000 on `main` by hand.
- Or take the rule of the branch ("replace in main"), and then write the new reason text on `main` again.

In both cases you have one more small edit after the merge. The result is the same:

    if
        any of the following conditions is true :
            - ( the type of 'the loan' is "Car" and the requested amount of 'the loan' is more than 70,000 )
            - ( the type of 'the loan' is "Education" and the requested amount of 'the loan' is more than 45,000 )
            - ( the type of 'the loan' is "Personal" and the requested amount of 'the loan' is more than 80,000 )
    then
        reject 'the loan' because "1.3: this type of loan has a lower limit, please ask for less" ;

Your reason text can be different.

</details>
