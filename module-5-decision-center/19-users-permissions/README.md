# Video 19: Users, roles and permissions

Video: https://youtu.be/it57AQE0V-s

This video changes settings in Decision Center only, and no rule. So there is no new project file. Use your project from video 18, or publish `loan-lab-18-finished.zip` from the folder of video 18.

## In the video

Sign in as an administrator (in the lab image: odmAdmin).

1. ADMINISTRATION, tab Groups: create the group "credit authors" with the permission Full Authoring and the member rtsUser1.
2. Create the group "auditors" with the permission Read Only and the member rtsUser2.
3. Tab Project Security: move the mouse over loan-service, and click the pencil. Choose "Enforce security", tick both groups, and click Done.
4. Sign out, and sign in as rtsUser2. The income rule can be read. The pencil is grey, and there is no plus.
5. Sign out, and sign in as rtsUser1. The same rule can be edited.

Remember: the permission of a group counts only in a service where the security is enforced.

These users are part of IBM's developer image and have simple passwords that everybody knows. Use them only on your own computer.

## Go back to the state before

Tab Project Security: pencil of loan-service, "Do not enforce security", Done. Then delete the two groups in the tab Groups.

## Your turn

The bank has a group of trainees. They may read loan-service, and nothing more. They must not see the Miniloan Service at all. Create the group, find the right settings, and prove both points with a second user.

<details>
<summary>Show the answer</summary>

1. Create the group "trainees" with the permission Read Only. Take rtsUser2 out of "auditors", and make this user a member of "trainees". (One user can be in several groups, but then the test proves less.)
2. Project Security of loan-service: the security is enforced already. Tick "trainees" too.
3. Project Security of Miniloan Service: here nobody asks for a group yet, so everybody can see it. Choose "Enforce security", and tick only the groups that may enter, for example "credit authors". Leave "trainees" and "rtsUsers" without a tick: every lab user is a member of "rtsUsers".
4. Sign in as rtsUser2. The library shows loan-service and Loan Validation Service, but not Miniloan Service. In the income rule, the pencil is grey.

When you are finished, set Miniloan Service back to "Do not enforce security".

</details>
