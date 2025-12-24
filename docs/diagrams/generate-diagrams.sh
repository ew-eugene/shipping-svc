for file in *.puml; do
    base_file=$(basename "$file")
    plantuml -tpng "$base_file" -o "generated"
done
