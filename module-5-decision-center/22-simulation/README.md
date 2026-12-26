# Video 22: Simulation

Video: https://youtu.be/cH1yM1nNvqc

What happens if the limit for car loans goes from 80,000 to 100,000? Four hundred requests give the answer.

- `simulation loans.xlsx`: 400 invented requests in the format of Decision Center, without expected results.
- `simulation-loans.csv`: the same requests as plain text.

## Before you start

You need the project `loan-service` from video 21, with the repaired rule. If you do not have it, import `loan-lab-21-finished.zip` from the [folder of video 21](../21-testing-scenarios). Read "Before you start" there first, because Decision Center cannot import it while an old `loan-service` is still there.

The limit for car loans in `1-3 type limits` must be 80,000.

## In the video

Open `loan-service`, main, tab Simulations. Work through its small menu from left to right.

1. **Metrics** (plus, fill in, save):

| Name | Type | Expression |
|---|---|---|
| approved loan | Boolean | `'the loan' is approved` |
| loan type | Domain | `the type of 'the loan'` |
| approved amount | Numeric | `the requested amount of 'the loan' when 'the loan' is approved` |
| loan fee | Numeric | `the fee of 'the loan'` |

2. **KPIs**:

| Name | Expression |
|---|---|
| number of approved loans | `number of 'approved loan'` |
| approved loans by type | `number of 'approved loan' grouped by 'loan type'` |
| approved money | `sum of 'approved amount'` |
| sum of the fees | `sum of 'loan fee'` |

3. **Data**: plus, choose `simulation loans.xlsx`, name "400 requests", Create.
4. **Report Formats**: plus, name "car limit report", Add section, then Actions > Add KPI... > the KPI > Center, for all four KPIs.
5. **Simulations**: plus, name "car limit simulation", report title "car limit 80000", Save and Run. The numbers under "Sample Report View" are invented by Decision Center.
6. **Reports**: open the report.
7. Create a branch "what if 100000". There, change the car limit in `1-3 type limits` to 100,000.
8. In the branch, open the same simulation, change the report title to "car limit 100000", Save and Run.
9. Open the new report, click the icon with the two arrows, choose the report from main, Compare. Every chart has its own scale, so compare the numbers.

## The results

| Car limit | Approved | Car | Home | Education | Personal | Approved money | Fees |
|---|---|---|---|---|---|---|---|
| 80,000 | 262 | 77 | 91 | 38 | 56 | 48,867,000 | 104,410 |
| 100,000 | 295 | 110 | 91 | 38 | 56 | 51,843,000 | 109,000 |

The file has 400 requests: 164 of them are for cars.

If your numbers are different, look at the rules first: `1-3 type limits` (80,000, 45,000 and 75,000) and `1-5 number of debts` ("more than 2").

## Your turn

Somebody says: 90,000 would be a good compromise. Write down your guess first: is the number of approved loans closer to 262, or closer to 295? Then create a branch, change the one number, and run the simulation again.

<details>
<summary>Show the answer</summary>

| Car limit | Approved | Car | Approved money | Fees |
|---|---|---|---|---|
| 90,000 | 277 | 92 | 50,132,000 | 106,660 |

That is 15 more than today, and 18 less than with 100,000. So it is almost in the middle, a little closer to 80,000.

</details>

The requests are invented. The result says something about these 400 requests, and nothing about a real bank.
