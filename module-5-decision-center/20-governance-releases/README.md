# Video 20: Governance, releases and approval

Video: https://youtu.be/lU9eno3RIPo

- Start: your project from video 18 or 19, or `loan-lab-18-finished.zip` from the folder of video 18.
- `loan-lab-20-finished.zip`: the rules of the release "Spring 2027" (car loans up to 80,000, and a review for requests from India above 100,000).
- `loan-lab-20-solution.zip`: the rules after "Your turn", release "Summer 2027" (personal loans up to 90,000).

A zip holds the rules only. Releases, activities and approvals live in Decision Center.

You can bring a zip into Decision Center without Eclipse: library, icon "Import Decision Service", choose the zip, Import. If a service with the same name exists already, look first at what you would lose: a deleted service is gone with its whole history.

## Before you start

You need the security and the two groups from video 19. The approver (rtsUser2) must be in "credit authors", not only in "auditors": Read Only is not enough to approve. Change the group **before** you create the release, and then sign in again. In our test, the approver stayed locked out of a release that was older than the change.

These users are part of IBM's developer image and have simple passwords that everybody knows. Use them only on your own computer.

## In the video

1. As odmAdmin: loan-service, tab Releases, link "Use Decision Governance Framework", Yes. We found no way to switch it back: "Initial Release" has no Delete. So use a practice project.
2. Plus: release "Spring 2027". Type the name of the approver (rtsUser2) and press Tab. A plus must appear beside the field. Check the approver again after Create.
3. In the release, plus, New Change Activity: "amendment 1", approver rtsUser2, author rtsUser1.
4. As rtsUser1: Work, "amendment 1". Rule `1-3 type limits`: car limit 80,000. Rule `4 review`: one more line. Then click "Working" beside the name, and choose "Finish working".

   ```
   - ( the country of 'borrower' is India and the requested amount of 'the loan' is more than 100,000 )
   ```

5. As odmAdmin: status "Proceed to approval".
6. As rtsUser2: compare first (merge button, release "Spring 2027", Merge; nothing can be changed there). Then "Not Reviewed", "Approve changes".
7. As odmAdmin: New Validation Activity with a tester. When the tests are done: finish, proceed, approve.
8. The release itself: "Proceed to approval", and the approver approves it.

The branch `main` does not get these changes. The next release starts from "Spring 2027".

## Your turn

Create a release "Summer 2027" with the goal: personal loans up to 90,000. Let the author make a mistake first: 9,000. As the approver, find it, reject it, and write a helpful comment. Then repair it, and go the whole way to Complete.

<details>
<summary>Show the answer</summary>

1. New release "Summer 2027", parent "Spring 2027", approver rtsUser2. New change activity with the author rtsUser1.
2. Author: rule `1-3 type limits`, personal limit 9,000. Finish working. Owner: Proceed to approval.
3. Approver: compare with the release. The new text says 9,000, the goal says 90,000. Choose "Reject changes", and write for example: "The goal says 90,000, the rule says 9,000. Please correct the personal limit."
4. The activity is In Progress again, and your comment stands at the top. The author chooses "Resume working", corrects the number to 90,000, and finishes again.
5. Proceed, compare again, approve. Then the validation activity, and the approval of the release.

The rules at the end are in `loan-lab-20-solution.zip`.

</details>
