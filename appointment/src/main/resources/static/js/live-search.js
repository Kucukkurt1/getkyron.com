/**
 * TRUE LIVE SEARCH - NO ENTER KEY REQUIRED
 */
window.LiveSearch = {
    searchTimeout: null,
    dropdown: null,
    results: null,
    searchInput: null,
    hiddenInput: null,
    
    init: function(searchInputId, dropdownId, resultsId, hiddenInputId) {
        this.searchInput = document.getElementById(searchInputId);
        this.dropdown = document.getElementById(dropdownId);
        this.results = document.getElementById(resultsId);
        this.hiddenInput = document.getElementById(hiddenInputId);
        
        if (!this.searchInput) {
            console.error('Search input not found:', searchInputId);
            return;
        }
        
        const self = this;
        
        // STRICT: Prevent Enter key - multiple layers
        this.searchInput.addEventListener('keydown', function(e) {
            if (e.key === 'Enter' || e.keyCode === 13) {
                e.preventDefault();
                e.stopPropagation();
                e.stopImmediatePropagation();
                return false;
            }
        }, true);
        
        this.searchInput.addEventListener('keypress', function(e) {
            if (e.key === 'Enter' || e.keyCode === 13) {
                e.preventDefault();
                e.stopPropagation();
                e.stopImmediatePropagation();
                return false;
            }
        }, true);
        
        // Prevent form submission
        const form = this.searchInput.form;
        if (form) {
            form.addEventListener('submit', function(e) {
                if (document.activeElement === self.searchInput) {
                    e.preventDefault();
                    e.stopPropagation();
                    return false;
                }
            }, true);
        }
        
        // TRUE LIVE SEARCH - Input event (fires on EVERY keystroke)
        this.searchInput.addEventListener('input', function(e) {
            const query = e.target.value.trim();
            self.performSearch(query);
        }, false);
        
        // Focus: show results if query exists
        this.searchInput.addEventListener('focus', function() {
            const query = self.searchInput.value.trim();
            if (query.length >= 1) {
                self.performSearch(query);
            }
        });
        
        // Blur: hide dropdown with delay
        this.searchInput.addEventListener('blur', function() {
            setTimeout(function() {
                if (self.dropdown) {
                    self.dropdown.classList.add('hidden');
                }
            }, 250);
        });
    },
    
    performSearch: function(query) {
        if (this.searchTimeout) {
            clearTimeout(this.searchTimeout);
        }
        
        if (!query || query.trim().length < 1) {
            if (this.dropdown) {
                this.dropdown.classList.add('hidden');
            }
            return;
        }
        
        const self = this;
        this.searchTimeout = setTimeout(function() {
            const trimmedQuery = query.trim();
            fetch('/api/customers/search?query=' + encodeURIComponent(trimmedQuery), {
                method: 'GET',
                headers: { 'Accept': 'application/json' },
                cache: 'no-cache'
            })
                .then(function(response) {
                    if (!response.ok) throw new Error('Search failed');
                    return response.json();
                })
                .then(function(customers) {
                    if (Array.isArray(customers)) {
                        self.displayResults(customers);
                    }
                })
                .catch(function(error) {
                    console.error('Search error:', error);
                    if (self.results) {
                        self.results.innerHTML = '<div class="px-4 py-2 text-sm text-rose-400">Error searching. Please try again.</div>';
                        if (self.dropdown) {
                            self.dropdown.classList.remove('hidden');
                        }
                    }
                });
        }, 150);
    },
    
    displayResults: function(customers) {
        if (!this.results || !this.dropdown) return;
        
        if (customers.length === 0) {
            this.results.innerHTML = '<div class="px-4 py-2 text-sm bg-[#1e293b] text-slate-100">No customers found</div>';
            this.dropdown.classList.remove('hidden');
            return;
        }
        
        const self = this;
        this.results.innerHTML = customers.map(function(customer) {
            const safeName = (customer.name || '').replace(/'/g, "\\'").replace(/"/g, '&quot;').replace(/\n/g, '');
            const safePhone = (customer.phoneNumber || '').replace(/'/g, "\\'").replace(/"/g, '&quot;');
            return '<div class="px-4 py-2 hover:bg-indigo-500/20 cursor-pointer transition bg-[#1e293b] text-slate-100 border-b border-slate-700" onclick="window.LiveSearch.selectCustomer(' + customer.id + ', \'' + safeName + '\', \'' + safePhone + '\')"><div class="flex items-center justify-between"><div><div class="text-sm font-medium text-slate-100">#' + customer.id + ' - ' + customer.name + '</div>' + (customer.phoneNumber ? '<div class="text-xs text-slate-400">' + customer.phoneNumber + '</div>' : '') + '</div></div></div>';
        }).join('');
        
        this.dropdown.classList.remove('hidden');
    },
    
    selectCustomer: function(id, name, phone) {
        if (this.hiddenInput) {
            this.hiddenInput.value = id;
        }
        if (this.searchInput) {
            this.searchInput.value = '#' + id + ' - ' + name;
        }
        if (this.dropdown) {
            this.dropdown.classList.add('hidden');
        }
        
        const selectedDiv = document.getElementById('selectedCustomer');
        const selectedText = document.getElementById('selectedCustomerText');
        if (selectedDiv && selectedText) {
            selectedText.textContent = 'Selected: #' + id + ' - ' + name + (phone ? ' (' + phone + ')' : '');
            selectedDiv.classList.remove('hidden');
        }
    }
};
