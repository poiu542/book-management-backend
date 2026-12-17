#!/bin/bash
# 사용법: ./measure/measure.sh [라벨]
LABEL="${1:-unlabeled}"
BASE="http://localhost:8080"
TS=$(date +%Y%m%d-%H%M%S)
OUT="measure/results/${LABEL}-${TS}.txt"
mkdir -p measure/results

FMT='%{size_download}\t%{time_starttransfer}\t%{time_total}\n'

{
echo "=== 측정: ${LABEL} / ${TS} ==="
echo
echo "[환경]"
echo "도서 건수 : $(docker exec book-mysql mysql -ubookuser -pbookpw bookdb -N -e 'SELECT COUNT(*) FROM books;' 2>/dev/null)"
echo "표지 원본 : $(wc -c < measure/cover-sample.png) bytes"
echo "Base64    : $(wc -c < /tmp/cover.b64) chars"
echo

for i in 1 2 3; do curl -s -o /dev/null "${BASE}/api/books"; done
echo "[워밍업 3회 완료]"
echo

echo "[GET /api/books] 목록 조회 5회"
echo "회차	응답크기(B)	첫바이트(s)	총시간(s)"
for i in 1 2 3 4 5; do
  printf "%s\t" "$i"
  curl -s -o /dev/null -w "$FMT" "${BASE}/api/books"
done
echo

echo "[GET /api/books/1] 단건 조회 5회"
echo "회차	응답크기(B)	첫바이트(s)	총시간(s)"
for i in 1 2 3 4 5; do
  printf "%s\t" "$i"
  curl -s -o /dev/null -w "$FMT" "${BASE}/api/books/1"
done
echo

echo "[DB 용량]"
docker exec book-mysql mysql -ubookuser -pbookpw bookdb -N -e "
SELECT CONCAT(table_name,' | rows=',table_rows,
 ' | data=',ROUND(data_length/1024/1024,2),'MB',
 ' | index=',ROUND(index_length/1024/1024,2),'MB')
FROM information_schema.tables WHERE table_schema='bookdb';" 2>/dev/null
echo

echo "[컬럼 타입]"
docker exec book-mysql mysql -ubookuser -pbookpw bookdb -N -e "
SELECT CONCAT(column_name,' : ',column_type)
FROM information_schema.columns
WHERE table_schema='bookdb' AND table_name='books'
 AND column_name IN ('cover_image_url','content');" 2>/dev/null
} | tee "${OUT}"

echo
echo "저장됨: ${OUT}"
